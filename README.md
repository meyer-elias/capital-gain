# Code Challenge: Capital Gains

---

## Contexto

O objetivo deste exercício é implementar um programa de linha de comando (CLI) que calcula o imposto a ser
pago sobre lucros ou prejuízos de operações no mercado financeiro de ações.

Para melhor entendimento, consulte o documento [Challenge Capital Gain](/docs/Code_Challenge__Ganho_de_Capital_ptbr.pdf)

----

## Considerações

A solução desenvolvida utilizou as seguintes tecnologias:

- **Java 21 (21.0.2-openJdk)**;
- **Gradle (gradle-8.10)**;

Além disso, as bibliotecas abaixo foram utilizadas:

- **Json Jackson (jackson-databind:2.18.3)**: Para manipulações em Json;
- **Testes Unitários**:
    - Junit5 (5.10.0);
    - Assertj (3.27.2);
    - json-unit-assertj (4.1.0);

O projeto segue a **Arquitetura Hexagonal**, para isolar o domínio e permitir novos **adapters** (ex.: HTTP) sem alterá-lo.
O `module-info` do core exporta apenas a camada `application`: o adapter não enxerga o domínio.

```
/capital-gain (root)
├── capital-gain-core (module)
│   └── com.nubank.capitalgain.core
│       ├── calculator
│       │   ├── application          Porta (use case) e DTOs: mapeia e delega ao domínio
│       │   │   └── dto
│       │   └── domain
│       │       ├── model            Trade, Portfolio, OperationResult (TaxResult | OperationError)
│       │       ├── service          CapitalGainSimulation, TaxPolicy
│       │       └── exception
│       └── commons                  Value objects: Money, Quantity, Percentage
└── capital-gain-adapter-cli (module)
    └── com.nubank.capitalgain.adapter.cli
        ├── in                       Leitura do stdin, escrita do stdout (JSON)
        └── CapitalGainMain.java
```

### Design

- **Value objects** (`commons`): `Money`, `Quantity` e `Percentage` são imutáveis e concentram arredondamento e validação,
  evitando o uso de tipos primitivos soltos.
- **`Portfolio`** (agregado): o estado de uma simulação — posição, preço médio ponderado e prejuízo acumulado.
  A venda calcula o ganho, baixa a posição e deduz o prejuízo numa única operação, e protege a invariante de nunca
  vender mais do que a posição.
- **`TaxPolicy`** (policy): regra do imposto — 20% sobre o lucro, com isenção para operações de até R$ 20.000,00.
- **`CapitalGainSimulation`** (domain service): processa as operações de uma linha, em ordem, e devolve um resultado
  por operação. Cada execução cria o seu próprio `Portfolio`, garantindo que as linhas sejam simulações independentes.
- **`OperationResult`** (sealed interface): o resultado de cada operação é um `TaxResult` ou um `OperationError`.
  Por ser selado, o compilador obriga todo `switch` a tratar os dois casos.

### Venda acima da posição

Uma venda com quantidade maior que a posição atual não interrompe o processamento: aquela operação retorna um erro,
não altera o estado, e as seguintes são calculadas normalmente.

```
[{"operation":"buy", "unit-cost":10.00, "quantity": 10000}, {"operation":"sell", "unit-cost":20.00, "quantity": 11000}, {"operation":"sell", "unit-cost":20.00, "quantity": 5000}]
```
```
[{"tax":0.00},{"error":"Can't sell more stocks than you have"},{"tax":10000.00}]
```

### Testes

- Casos do enunciado (`CapitalGainSimulationTest`);
- Regras do `Portfolio` (preço médio, dedução de prejuízo, venda acima da posição) e da `TaxPolicy`;
- Mapeamento do use case e serialização JSON;
- Ponta a ponta do CLI (`TaxCalculatorAdapterCliTest`): o stdout contém apenas as linhas JSON.

Há informações de javadoc no código para facilitar a compreensão da solução.

## Executar

Descompacte o arquivo .zip. Após isso poderá executar:

##### Docker

Abra um 'shell' (terminal) e execute o seguinte comando na raiz do projeto:

```dockerfile
docker build -t capital-gain . && docker run -it capital-gain
```

##### Gradle e Java

É necessário o **Java 21** (o build usa a toolchain do Gradle). Na raiz do projeto:

```shell
./gradlew build
java -jar capital-gain-adapter-cli/build/libs/capital-gain-adapter-cli-1.0-SNAPSHOT.jar < input.txt
```

O arquivo de entrada tem uma simulação (lista JSON) por linha e termina com uma linha vazia. A saída, no stdout,
tem uma lista de resultados por linha de entrada. Com Docker, use `docker run -i capital-gain < input.txt`.
