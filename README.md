```markdown
# ReentrantLock vs Synchronized - Benchmark de Performance

Comparação de performance entre `ReentrantLock` e `synchronized` em cenários de alta concorrência usando JMH (Java Microbenchmark Harness).

## O Experimento

Simulei uma pizzaria onde:
- 25 cozinheiros produzem pizzas (producers)
- 25 entregadores pegam pizzas (consumers)
- Buffer compartilhado com apenas 2 posições
- 10.000 operações por thread

Dois cenários testados:
1. `BoundedBuffer` usando `ReentrantLock` com `Condition`
2. `BoundedBufferSynchronized` usando `synchronized` com `wait/notifyAll`

## Resultados

```
Benchmark                                  Mode  Cnt  Score   Error  Units
PizzariaBenchmark.benchmarkReentrantLock  thrpt    5  0.316 ± 0.063  ops/s
PizzariaBenchmark.benchmarkSynchronized   thrpt    5  0.164 ± 0.011  ops/s
```

**ReentrantLock foi 92% mais rápido** (quase o dobro de throughput).

## Por Que ReentrantLock Venceu?

**ReentrantLock:**
- Usa `signal()` - acorda apenas 1 thread esperando
- Tem Conditions separadas (`notFull` e `notEmpty`)
- Menos contenção, mais eficiente

**Synchronized:**
- Usa `notifyAll()` - acorda todas as threads
- Todas competem pelo lock novamente
- "Thundering herd" problem com 50 threads

## Como Rodar

### Requisitos
- Java 17+
- Maven 3.6+

### Executar Benchmark

```bash
mvn clean package
java -jar target/benchmarks.jar
```

O benchmark vai levar alguns minutos. Resultados aparecem no final.

## Estrutura do Projeto

```
src/main/java/com/example/pizzaria/
├── PizzariaBenchmark.java           # Configuração do JMH
├── BoundedBuffer.java               # Implementação com ReentrantLock
└── BoundedBufferSynchronized.java   # Implementação com synchronized
```

## Configuração do Benchmark

```java
@Warmup(iterations = 3, time = 2)      // 3 aquecimentos de 2s cada
@Measurement(iterations = 5, time = 3) // 5 medições de 3s cada
@Fork(1)                               // 1 processo JVM
```

### Parâmetros de Teste

- **OPERATIONS:** 10.000 por thread
- **PRODUCER_THREADS:** 25
- **CONSUMER_THREADS:** 25
- **Buffer capacity:** 2 (máxima contenção)
- **Sleep probability:** 10% (simula processamento real)

## Quando Usar Cada Um?

**Use ReentrantLock quando:**
- Alta concorrência (muitas threads)
- Precisa de tryLock, timed locks, interruptible locks
- Quer controle fino sobre sincronização

**Use synchronized quando:**
- Baixa concorrência
- Código simples, legibilidade importa
- Performance não é crítica

## Tecnologias

- Java 17
- JMH 1.37 (Java Microbenchmark Harness)
- Maven 3.13.0

## Autor

Giovanni Leopoldo Rozza

## Licença

MIT
```