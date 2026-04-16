# T4 – TSP: Heurísticas de Inserção

Trabalho Prático 4 – Resolução de Problemas com Grafos  
Orientador: Prof. Me Ricardo Carubbi

## Descrição

Implementação de duas heurísticas de construção de circuitos (tours) para o **Traveling Salesman Problem (TSP)**:

- **Nearest Insertion** – a cada passo, encontra o nó do circuito atual mais próximo da nova cidade e a insere logo após ele.
- **Smallest Insertion** *(Cheapest Insertion)* – a cada passo, encontra a posição (aresta) do circuito que produz o **menor aumento** no comprimento total ao inserir a nova cidade.

## Heurísticas

### Nearest Insertion
1. Para a cidade `p` a ser inserida, percorre todos os nós do circuito atual.
2. Identifica o nó `n` com menor `distanceTo(p)`.
3. Insere `p` imediatamente após `n`.

### Smallest Insertion (Cheapest Insertion)
1. Para a cidade `p` a ser inserida, percorre todas as **arestas** `(i → j)` do circuito.
2. Calcula o aumento de custo: `dist(i,p) + dist(p,j) − dist(i,j)`.
3. Insere `p` na posição que produz o **menor aumento**.

## Estrutura do projeto

```
t4-tsp/
├── README.md
├── dados/
│   ├── tsp10.txt
│   ├── usa13509.txt
└── src/
    ├── Main.java
    ├── Point.java
    ├── Tour.java
    └── TSPVisualizer.java
```

## Compilação e execução

```bash
# Compilar (a partir da pasta src/)
javac *.java

# Executar com arquivo de debug
java Main ../dados/tsp10.txt

# Executar com a instância final
java Main ../dados/usa13509.txt
```

## Vídeo

https://youtu.be/24VumssKQc8
