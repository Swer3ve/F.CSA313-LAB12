# Лаб 12: Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

- Нэр: Г.Эрхэмбаяр
- Оюутны код: B232270055

## Орчин

`java -version`:

```
java version "27" 2026-09-15
Java(TM) SE Runtime Environment (build 27+35-2325)
Java HotSpot(TM) 64-Bit Server VM (build 27+35-2325, mixed mode, sharing)
```

`mvn -version`:

```
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: C:\Users\erhem\Documents\Batalgaa\apache-maven-3.10.0
Java version: 27, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-27
Default locale: en_US, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Хэсэг A: FSM (Mermaid)

Спецификацийг `GumballMachine.java`-гийн толгойн тайлбараас авав. Шошго нь `event [guard] / activity (буцаах утга)` хэлбэртэй.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

Нийт 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2. `refill(n)` [n <= 0] нь дурын төлөвт `false` буцааж, юу ч өөрчлөхгүй.

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест бүр: тухайн төлөвт хүргэх богино бэлтгэл (`new GumballMachine(n)`, `ready(n)`, `soldOut()`) + нэг event + assert (очих төлөв, буцаах утга, үлдэгдэл, dispensed). Тестүүд `src/test/java/mn/edu/must/sqat/GumballMachineTest.java`-д байна.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positive_goesIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zero_goesSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `idle_insertCoin_goesReady` |
| 2 | IDLE | ejectCoin | — | IDLE | `idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE | `idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_staysIdle` |
| 5 | READY | insertCoin | — | READY | `ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | `ready_ejectCoin_goesIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_moreThanOne_goesIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastOne_goesSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_goesIdle` |
| — | дурын | refill(n) | n <= 0 | өөрчлөлтгүй | `any_refillNonPositive_ignored` |

Үр дүн (`results/mvn-test-B.txt`):

```
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

13 шилжилт + эхлэлийн 2 + `refill(n <= 0)` = 16 тест, бүгд ногоон.

**Юу баталсан, юу баталж чадахгүй вэ.** Тестүүд нь шилжилт бүрийг ядаж нэг удаа гүйцэтгэж, тухайн нэг алхамын дараах төлөв, буцаах утга, үлдэгдэл спецификацитай таарч байгааг баталсан (шилжилтийн 100% хамралт). Гэхдээ тест бүр зөвхөн нэг шилжилтийг, assert хийсэн талбаруудаар нь шалгадаг. Assert хийгээгүй талбар (жишээ нь `hasCoin`) буруу утгатай үлдэх, эсвэл хэд хэдэн шилжилт дараалсны дараа л илрэх алдааг эдгээр тест барьж чадахгүй. Тиймээс бүх тест ногоон байгаа нь "машин бүх дараалал дээр зөв ажиллана" гэсэн баталгаа биш.

## Хэсэг C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` нь JUnit тест хэлбэртэй. 4 event (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`)-ээс бүтэх 0–5 урттай бүх дарааллыг 3 эхлэл (0, 1, 3 бохь) дээр гүйцэтгээд, дараалал бүрийн төгсгөлд I1–I3-ийг шалгана. Гүнийг 0, 1, 2, … гэж өсгөж хайдаг (iterative deepening) тул хамгийн түрүүнд олдсон зөрчил нь хамгийн богино дараалал байна. Зөрчил олдсон ч хайлт зогсохгүй, бүх дарааллыг тоолсны эцэст `assertEquals(0, violations)` шалгана.

Үр дүн (`results/checker-bug.txt`):

```
=== Bounded model checker (depth 0..5, initial 0/1/3) ===
Checked sequences (total):          4095
Checked sequences (non-empty):      4092
Violating sequences:                196
Shortest counterexample:            initial=1, sequence=[insertCoin, turnCrank], violated=I3: hasCoin == true <=> state == READY (state=SOLD_OUT, hasCoin=true, gumballs=0)
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
[ERROR] BUILD FAILURE
```

4^0 + 4^1 + … + 4^5 = 1365 дараалал × 3 эхлэл = **4095** (хоосныг тооцохгүй бол 4092) дараалал шалгаснаас **196** нь инвариант зөрчсөн.

**Хамгийн богино сөрөг жишээ:** эхний бохь = 1, `insertCoin → turnCrank`. Сүүлийн бохь гарсны дараа машин `SOLD_OUT` төлөвт шилжсэн ч `hasCoin = true` хэвээр үлдсэн тул I3 (`hasCoin <=> state == READY`) зөрчигдсөн.

**Хэсэг B яагаад алдсан бэ.** `ready_turnCrank_lastOne_goesSoldOut` тест яг энэ дарааллыг (`ready(1)` + `turnCrank`) гүйцэтгэдэг. Гэхдээ зөвхөн төлөв (`SOLD_OUT`), буцаах утга, үлдэгдэл, `dispensed`-ийг assert хийдэг бөгөөд `hasCoin`-ийг шалгадаггүй. Шилжилтийн хамралт нь "энэ шилжилтийг гүйцэтгэсэн" гэдгийг л баталдаг. Assert хийгээгүй талбарт үлдсэн буруу утгыг барихгүй. Харин checker нь тест бичигчийн санасан assert-аас хамааралгүйгээр бүх дарааллын төгсгөлд нийт инвариантыг шалгадаг тул алдааг олсон.
