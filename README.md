# Java Studies

> Repositório de estudos em **Java 22+**, reunindo estruturas de dados, algoritmos, exercícios de LeetCode, estudos de caso, recursos modernos da linguagem e demos de GC.

![Java](https://img.shields.io/badge/Java-22%2B-orange?style=flat-square&logo=openjdk)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven)
![JUnit 5](https://img.shields.io/badge/Testes-JUnit%205-25A162?style=flat-square)
![Status](https://img.shields.io/badge/Status-Em%20progresso-yellow?style=flat-square)

## Tecnologias

- Java 22+ (records, switch expressions, sealed interfaces, pattern matching e unnamed patterns)
- Maven
- JUnit 5 (Jupiter) para testes

## Como executar

```bash
# Compilar o projeto
mvn compile

# Rodar os testes
mvn test

# Executar uma classe específica (com main)
mvn compile exec:java -Dexec.mainClass="arrays.NestedLoops"
```

## Estrutura do projeto

```text
src/main/java
├── arrays/               # Exercícios clássicos de arrays (LeetCode)
├── datastructures/       # Estruturas de dados e algoritmos de junção
├── gc/                   # Demos de Garbage Collection (G1)
├── ica/                  # Estudos de caso (ICA) aplicados
│   ├── bank/             # Processamento de transações bancárias
│   ├── librarysystem/    # Sistema de biblioteca (empréstimos, filas, relatórios)
│   └── task/             # Ordenação e manipulação de tarefas com Streams
├── objects/              # Modelagem de objetos e recursos da linguagem
├── patternmatching/      # Pattern matching for switch com sealed interfaces e records
├── patternsofinstanceof/ # Pattern matching com instanceof, sealed interfaces e generics
├── recordspatterns/      # Records, Record Patterns e Sealed Class
│   └── unnamed/          # Variáveis e padrões não nomeados (Java 22+)
└── switchexpressions/    # Switch expressions e exaustividade com sealed interfaces

src/test/java
└── arrays/TwoSumArrayTest.java
```

## Conteúdo por pacote

### `arrays`
Exercícios de manipulação de arrays, típicos de entrevistas técnicas:
- **TwoSumArray** - soma de dois números que atingem um valor alvo, usando `HashMap`.
- **MedianSortedArrays** - mediana de dois arrays ordenados.
- **NestedLoops** - combinações de pares entre duas listas.

### `datastructures`
Estruturas de dados e algoritmos clássicos implementados do zero:
- **RopeStructure** - árvore binária (Rope) para manipulação eficiente de strings grandes.
- **SkipListStructure** - lista com múltiplas camadas para busca em tempo logarítmico.
- **KDTreeStructure** - árvore k-dimensional para busca espacial (nearest neighbor em 2D).
- **SortMergeJoin** - algoritmo de junção por ordenação e intercalação (sort-merge join).
- **HashJoinAlgorithms** - algoritmo de junção baseado em tabela hash (hash join).

### `gc`
Demos de Garbage Collection com foco no coletor G1:
- **G1IdleDemo**, **G1LatencyImprovementsDemo** e **G1ThreeInOneDemo** - experimentos de latência, idle e pausas do G1.

### `objects`
Modelagem de objetos com recursos avançados de Java:
- **Parcel** - exemplo prático de *receiver parameters* com anotações `TYPE_USE`.
- **ImmutableStack** - pilha imutável e persistente, implementada como lista encadeada.

### `switchexpressions`
- **PlayerFactory** - factory usando switch expressions com `yield` e setas (`->`).
- **ExhaustivenessDemo** - exaustividade de `switch` com `sealed interface` e records.

### `patternsofinstanceof`
- **WildcardPatternExample** - wildcards genéricos (`? extends`) e pattern matching com `instanceof`.
- **EngineStreamManager** - sealed interfaces, records e filtragem com Streams.

### `patternmatching`
- **GestorLogistica** - pattern matching for switch (Java 21) com sealed interfaces (`Veiculo`), records (`Caminhao`, `Van`, `Drone`), padrões guardados (`when`) e ordenação de cases do mais específico para o mais genérico.

### `recordspatterns`
Estudos de records e record patterns:
- **FiltroCatalogoDemo**, **RecordPatternsInstanceof**, **RecordPatternsGenericsDemo** - record patterns em `instanceof`, com generics e filtragem.
- **RoteadorPagamentos** e **PagamentoWebhookDemo** - sealed interfaces, records e switch com guardas (`when`).
- **MultiplosConstrutores**, **RecordSerializacaoDemo**, **RecordsInterfaceDemo** e **StreamsComRecords** - construtores, serialização, interfaces e streams com records.
- **unnamed/** - cinco casos de variáveis e padrões não nomeados (`_`), recurso do Java 22+.

### `ica` (estudos de caso)
- **bank/TransactionProcessor** - processamento de transações entre contas, limites diários e relatórios (`BigDecimal`, `records`, `Streams`).
- **librarysystem/LibrarySystem** - sistema de biblioteca com catálogo, empréstimos, devoluções e fila de reservas.
- **task/TaskMain** - ordenação de tarefas por nome, prioridade e data de criação usando `Comparator` e Streams.

Cada estudo de caso em `ica/` possui documentação de fases (`fase-one.md`, `fase-two.md`, ...) descrevendo a evolução incremental da solução.

## Testes

Os testes ficam em `src/test/java` e usam JUnit 5. Atualmente há `arrays/TwoSumArrayTest.java` cobrindo `TwoSumArray`; execute tudo com `mvn test`.
