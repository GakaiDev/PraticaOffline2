# Simulador de SGBD para Plataforma de Streaming

Este projeto é uma simulação de um sistema Cliente-Servidor de streaming, desenvolvido como requisito avaliativo para a disciplina de Estrutura de Dados II da Universidade Federal Rural do Semi-Árido (UFERSA).

O foco principal da aplicação é a implementação de **Indexação de Banco de Dados em Memória** e políticas de **Cache Eviction (LRU)**, construídas integralmente do zero, sem o uso de coleções nativas do Java.

## Funcionalidades e Arquitetura

O sistema simula o motor interno de um banco de dados, dividindo a arquitetura em três camadas principais:

* **Armazenamento Físico (Lista Ligada):** Simula o disco rígido, armazenando os objetos complexos de forma sequencial com tempo de busca nativo de $O(n)$.
* **Indexação O(1) (Tabelas Hash):** Atuam como aceleradores de busca.
    * **Índice Primário:** Mapeia IDs para ponteiros de memória utilizando Método da Divisão e Encadeamento Exterior.
    * **Índice Secundário:** Atua como um tradutor textual, convertendo Nomes de filmes para IDs numéricos.
* **Cache Local LRU (Árvore AVL):** Simula a memória local do Cliente. Armazena os 50 filmes mais acessados em uma estrutura balanceada com custo de busca estrito de $O(\log n)$, minimizando requisições custosas à rede.

## Estrutura do Projeto

O código-fonte segue princípios de responsabilidade única e está organizado nos seguintes pacotes:

* `/modelo`: Entidades de dados puros.
* `/estruturas`: Algoritmos de estruturas de dados construídos do zero (AVL, Hash, Lista).
* `/sistema`: Regras de negócio e orquestração (Servidor SGBD e Cliente Proxy).
* `/principal`: Interface de Usuário (CLI).


## Como Executar

1. Certifique-se de que o arquivo `filmes.csv` está no diretório raiz do projeto.
2. Compile o projeto
3. Execute a aplicação no arquivo Main.java dentro da pasta principal
