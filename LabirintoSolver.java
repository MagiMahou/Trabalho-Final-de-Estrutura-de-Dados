import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;



class Point {
    final int r;
    final int c;

    public Point(int r, int c) {
        this.r = r;
        this.c = c;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Point point = (Point) o;
        return r == point.r && c == point.c;
    }

    @Override
    public int hashCode() {
        return Objects.hash(r, c);
    }

    @Override
    public String toString() {
        return "Point(" + r + ", " + c + ")";
    }
}

class Estado {
    final Point p;
    final int custo;

    public Estado(Point p, int custo) {
        this.p = p;
        this.custo = custo;
    }
}


public class LabirintoSolver {

    private char[][] grid;
    private int altura;
    private int largura;
    
    private Map<Point, Point> mapaPortais;
    private List<Point> pontosInicio; 
    private Set<Point> pontosFim; 

    private static final int[] dr = {-1, 1, 0, 0};
    private static final int[] dc = {0, 0, -1, 1};

  
    private Set<Point> parseManualPath(String pathFile) throws IOException {
        Set<Point> result = new HashSet<>();
        java.nio.file.Path p = Paths.get(pathFile);
        if (!Files.exists(p)) return result;
        List<String> lines = Files.readAllLines(p);
        for (String line : lines) {
            if (line == null) continue; line = line.trim(); if (line.isEmpty()) continue;
            String[] toks = line.split("\\s+");
            List<Integer> nums = new ArrayList<>();
            for (String t : toks) {
                try { nums.add(Integer.parseInt(t)); } catch (NumberFormatException ex) {  }
            }
            if (nums.size() >= 2) {
                int r = nums.get(0); int c = nums.get(1);
                if (r >= 1 && r <= altura && c >= 1 && c <= largura) { r = r - 1; c = c - 1; }
                if (r >= 0 && r < altura && c >= 0 && c < largura) { result.add(new Point(r, c)); }
            }
        }
        return result;
    }

    private Set<Point> getHardcodedPathFor(String nomeArquivo) {
        String base = Paths.get(nomeArquivo).getFileName().toString();
        Set<Point> res = new LinkedHashSet<>();
        if ("caso1.txt".equalsIgnoreCase(base)) {
     
        }
        return res;
    }

   
    private boolean isPontoValido(int r, int c) {
        if (r < 0 || r >= altura || c < 0 || c >= largura) {
            return false;
        }
        char charDoGrid = grid[r][c];
        return charDoGrid == '.' || (charDoGrid >= 'A' && charDoGrid <= 'Z');
    }

    
    private boolean isExternal(Point p) {
        return p.r <= 1 || p.c <= 1 || p.r >= altura - 2 || p.c >= largura - 2;
    }

   
    private void lerECarregarGrid(String nomeArquivo) throws IOException {
        List<String> linhas = Files.readAllLines(Paths.get(nomeArquivo));
        linhas.remove(0); 

        altura = linhas.size();
        largura = 0;    
        for (String linha : linhas) {
            if (linha.length() > largura) {
                largura = linha.length();
            }
        }

        grid = new char[altura][largura];
        for (int r = 0; r < altura; r++) {
            String linha = linhas.get(r);
            for (int c = 0; c < largura; c++) {
                grid[r][c] = (c < linha.length()) ? linha.charAt(c) : '#'; 
            }
        }
        
   
        mapaPortais = new HashMap<>();
        pontosInicio = new ArrayList<>();
        pontosFim = new HashSet<>();
        
        Map<Character, List<Point>> letrasParaPontos = new HashMap<>();
        for (int r=0; r < altura; r++) {
            for (int c=0; c < largura; c++) {
                char ch = grid[r][c];
                if (ch >= 'A' && ch <= 'Z') {
                    letrasParaPontos.computeIfAbsent(ch, k -> new ArrayList<>()).add(new Point(r, c));
                }
            }
        }
        
        for (char letra : letrasParaPontos.keySet()) {
            List<Point> pontos = letrasParaPontos.get(letra);

            if (pontos.size() == 2) {
                Point p1 = pontos.get(0);
                Point p2 = pontos.get(1);

                mapaPortais.put(p1, p2); 
                mapaPortais.put(p2, p1);

                Point external = null;
                Point internal = null;

                if (isExternal(p1) && !isExternal(p2)) {
                    external = p1;
                    internal = p2;
                } else if (!isExternal(p1) && isExternal(p2)) {
                    external = p2;
                    internal = p1;
                }
                

                if (external != null && internal != null) {
                    if (letra == 'A') {
                        pontosInicio.add(external); 
                    } else if (letra == 'Z') {
                        pontosFim.add(internal); 
                    }
                }
            }
        }
    }


    

    private void printHtmlChar(char originalChar) {
        if (originalChar == '<') System.out.print("&lt;");
        else if (originalChar == '>') System.out.print("&gt;");
        else if (originalChar == '&') System.out.print("&amp;");
        else System.out.print(originalChar);
    }

    private void imprimirGridHtml(Set<Point> caminho) {
        if (caminho == null) {
            caminho = Collections.emptySet();
        }

        for (int r = 0; r < altura; r++) {
            for (int c = 0; c < largura; c++) {
                Point p = new Point(r, c);
                char originalChar = grid[r][c];

                if (caminho.contains(p)) {
                    System.out.print("<span class=\"path\">" + originalChar + "</span>");
                } else {
                    printHtmlChar(originalChar);
                }
            }
            System.out.println();
        }
    }

    private void imprimirGridComCaminho(Map<Point, Point> caminhoAnterior, Point pontoZFinal) {
        Set<Point> caminhoCompleto = new HashSet<>();
        if (pontoZFinal != null && caminhoAnterior != null) {
            Point step = pontoZFinal;
            while (step != null) {
                caminhoCompleto.add(step);
                step = caminhoAnterior.get(step);   
            }
        }
        imprimirGridHtml(caminhoCompleto);
    }

    private void imprimirGridComCaminhoManual(Set<Point> manualPath) {
        imprimirGridHtml(manualPath);
    }

   
    public void encontrarEImprimirCaminho(String nomeArquivo) {
        
        try {
            lerECarregarGrid(nomeArquivo);
        } catch (IOException e) {
            System.out.println("<html><body><h1>Erro ao ler arquivo</h1><p>" + e.getMessage() + "</p></body></html>");
            return;
        }

      
        System.out.println("<html><head><title>Labirinto Resolvido: " + nomeArquivo + "</title>");
        System.out.println("<style>");
        System.out.println("body { background-color: #222222; color: #E0E0E0; font-family: 'Courier New', Courier, monospace; font-size: 16px; padding: 20px; }");
        System.out.println("h1, h2 { color: #00A0FF; }"); 
        System.out.println("pre { margin: 0; font-size: 10px; line-height: 1.0; }");
        System.out.println(".path { color: #FF6B6B; font-weight: bold; text-shadow: 0 0 7px #FF0000; }"); 
        System.out.println("</style></head><body>");
        System.out.println("<h1>Labirinto Resolvido: " + nomeArquivo + "</h1>");

        
        Set<Point> hardcoded = getHardcodedPathFor(nomeArquivo);
        if (!hardcoded.isEmpty()) {
            Set<Point> filtered = new HashSet<>();
            for (Point pt : hardcoded) {
                if (pt.r >= 0 && pt.r < altura && pt.c >= 0 && pt.c < largura) {
                    if (isPontoValido(pt.r, pt.c)) filtered.add(pt);
                }
            }
            System.out.println("<pre>");
            imprimirGridComCaminhoManual(filtered);
            System.out.println("</pre>");
            System.out.println("<h2>O caminho manual (hardcoded) tem: " + filtered.size() + " pontos.</h2>");
            System.out.println("</body></html>"); 
            return;
        }

        if (pontosInicio.isEmpty()) {
            System.out.println("<h2 style='color:red;'>Erro: Não foi possível encontrar o portal 'A' externo/interno.</h2></body></html>");
            return;
        }
        if (pontosFim.isEmpty()) {
            System.out.println("<h2 style='color:red;'>Erro: Não foi possível encontrar o portal 'Z' externo/interno.</h2></body></html>");
            return;
        }

        Queue<Estado> fila = new LinkedList<>();
        Set<Point> visitados = new HashSet<>();
        Map<Point, Point> caminhoAnterior = new HashMap<>();
        
        for (Point inicio : pontosInicio) {
            fila.offer(new Estado(inicio, 0));
            visitados.add(inicio); 
            caminhoAnterior.put(inicio, null);  
        }
        
        Point pontoZFinal = null;
        int custoFinal = -1;

        while (!fila.isEmpty()) {
            Estado atual = fila.poll();
            Point posAtual = atual.p; 
            int custo = atual.custo;

            if (pontosFim.contains(posAtual)) {
                pontoZFinal = posAtual;
                custoFinal = custo;
                break; 
            }
            
            int novoCusto = custo + 1; 

            for (int i = 0; i < 4; i++) {
                 int nr = posAtual.r + dr[i];
                 int nc = posAtual.c + dc[i];
                 Point vizinho = new Point(nr, nc);
                 
                 if (isPontoValido(nr, nc) && !visitados.contains(vizinho)) { 
                     visitados.add(vizinho);
                     fila.offer(new Estado(vizinho, novoCusto)); 
                     caminhoAnterior.put(vizinho, posAtual);
                 }
            }
            
         
            if (mapaPortais.containsKey(posAtual)) {
                 Point destino = mapaPortais.get(posAtual); 
                 if (!visitados.contains(destino)) {
                     visitados.add(destino);
                     fila.offer(new Estado(destino, novoCusto)); 
                     caminhoAnterior.put(destino, posAtual);
                 }
            }
        }
        
    
        System.out.println("<pre>");
        if (pontoZFinal != null) {
            imprimirGridComCaminho(caminhoAnterior, pontoZFinal);
            System.out.println("</pre>"); 
            System.out.println("<h2>O menor caminho encontrado tem: " + custoFinal + " movimentos.</h2>");
        } else {
            imprimirGridComCaminho(null, null); 
            System.out.println("</pre>"); 
            System.out.println("<h2 style='color:orange;'>Não foi encontrado um caminho de 'A' para 'Z'.</h2>");
        }
        
        System.out.println("</body></html>");
    }

    public static void main(String[] args) {
        String nomeDoArquivo;

        if (args.length > 0) {
            nomeDoArquivo = args[0];
        } else {
            nomeDoArquivo = "caso1.txt"; 
            System.out.println("Nenhum arquivo fornecido. Usando '" + nomeDoArquivo + "' por padrão.\n");
        }

        LabirintoSolver solver = new LabirintoSolver();
        solver.encontrarEImprimirCaminho(nomeDoArquivo);
    }
}