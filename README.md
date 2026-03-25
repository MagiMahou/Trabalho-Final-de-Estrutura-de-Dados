# Labirintos com Portais 🌀

Este projeto é um software em Java desenvolvido para encontrar o caminho mais curto em labirintos 2D complexos. O algoritmo lida com regras de navegação específicas, incluindo o uso de **portais de teletransporte**.

## 📋 Sobre o Projeto

O programa lê um arquivo de texto contendo o mapa do labirinto e utiliza o algoritmo **BFS (Busca em Largura)** para calcular a rota ótima do ponto de início ao fim. A saída é gerada em um arquivo HTML para facilitar a visualização do caminho.

link para a apresentação de teste: https://youtu.be/CvQqQ8JZ_vY

### Regras do Labirinto
- **Caminho:** O jogador pode andar sobre pontos (`.`) e letras (`A-Z`).
- **Paredes:** Caracteres `#` e espaços em branco são obstáculos.
- **Portais:** Pares de letras idênticas (ex: `C` e `C`) funcionam como teletransportes.
- **Custo:** Cada movimento (andar ou teleportar) custa **1**.
- **Objetivo:** Ir do portal **'A' externo** (na borda do mapa) até o portal **'Z' interno** (no meio do mapa).

## 🚀 Como Rodar

### Passo a Passo

1. **Compile o código:**
   Abra o terminal na pasta do projeto e digite:

```bash

     javac LabirintoSolver.java
     
```

2. **Execute o programa:** 
Para rodar um caso de teste e gerar a visualização, use o comando abaixo (escolha o caso que quiser solucionar):

```bash

java LabirintoSolver caso1.txt > solucao1.html

```

Veja o Resultado: Abra o arquivo solucao.html criado no seu navegador. O caminho encontrado estará destacado em vermelho.