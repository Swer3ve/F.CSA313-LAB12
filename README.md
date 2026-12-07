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

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### Алдааны шалтгаан

Сөрөг жишээнд машин `SOLD_OUT` төлөвт `hasCoin = true` хэвээр үлдсэн. `turnCrank()` нь зоосыг зөвхөн `gumballs > 0` (→ IDLE) салаанд `hasCoin = false` болгодог, харин сүүлийн бохь гарч `SOLD_OUT` болох салаанд энэ талбарыг "мартсан" байна. Зоос аль ч салаанд зарцуулагддаг тул `hasCoin`-ийг салаа сонгохоос өмнө цэвэрлэх нь зөв засвар.

### D1: Регресс тест (засварын өмнө УЛААН)

Сөрөг жишээг `GumballMachineTest`-д энгийн JUnit тест болгон нэмсэн:

```java
@Test
void regression_lastGumball_coinNotKeptInSoldOut() {
    GumballMachine m = new GumballMachine(1);
    assertTrue(m.insertCoin());
    assertTrue(m.turnCrank());
    assertEquals(SOLD_OUT, m.getState());
    assertFalse(m.hasCoin(), "I3: hasCoin must be false when state is SOLD_OUT");
}
```

`results/mvn-test-regression-red.txt`:

```
[ERROR]   GumballMachineTest.regression_lastGumball_coinNotKeptInSoldOut:172 I3: hasCoin must be false when state is SOLD_OUT ==> expected: <false> but was: <true>
[ERROR] Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
[ERROR] BUILD FAILURE
```

### D2: Засвар

```diff
@@ public boolean turnCrank() {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;   // зоос зарцуулагдсан: SOLD_OUT болсон ч I3 хадгалагдана
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Засварын дараа checker (`results/checker-clean.txt`):

```
=== Bounded model checker (depth 0..5, initial 0/1/3) ===
Checked sequences (total):          4095
Checked sequences (non-empty):      4092
Violating sequences:                0
Shortest counterexample:            none
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Бүх тест (`results/mvn-test-final.txt`), регресс тест ногоон болсон:

```
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

(`GumballMachineTest` 17 + `ExplorerTest` 1 = 18.)

**"Гүн 5-д зөрчилгүй" нь баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн шалгасан хүрээнд л баталгаа: 4 event (`refill`-ийг зөвхөн `n = 2`-оор), 3 эхлэл (0, 1, 3), 5 хүртэл урттай дарааллууд. Илүү урт дараалал, өөр `refill(n)` утга, их тооны бохь, эсвэл олон урсгалын зэрэгцээ дуудлагаас үүдэх алдааг энэ checker харахгүй. Энэ машины төлөвийн орон зай бага тул гүн 5 практикт хангалттай байх магадлалтай ч, "алдаагүй" гэдгийг батлахын тулд бүх хүрэх боломжтой төлөвийг бүрэн хайх, эсвэл индукцаар батлах шаардлагатай.

## Commit-ууд

| Commit | Агуулга |
|---|---|
| ec82ce5 | Starter (tag: `Starter`) |
| cef08dd | A: Mermaid FSM diagram |
| c1048bd | B: transition tests (16 green) + `results/mvn-test-B.txt` |
| 26e2e23 | C: bounded model checker + `results/checker-bug.txt` |
| 06f7c1f | D1: regression test (red) + `results/mvn-test-regression-red.txt` |
| c52bd8c | D2: fix `turnCrank` (counterexample: initial=1, [insertCoin, turnCrank]) + `results/checker-clean.txt`, `results/mvn-test-final.txt` |

`src/main` зөвхөн D2-т өөрчлөгдсөн: `git diff Starter HEAD -- src/main` нь зөвхөн `GumballMachine.java`-ийн `turnCrank()` методод өөрчлөлт орсныг харуулна (`2 insertions(+), 2 deletions(-)`: `hasCoin = false;`-ийг зөөсөн 1+1 мөр, мөн засварын үед методын толгой мөрөнд санамсаргүй орсон догол 1+1 мөр).

## Дүгнэлт

**Загвараас тест гаргах vs инвариант шалгах.** Mermaid загвараас гаргасан 16 тест нь шилжилт бүрийг (100% шилжилтийн хамралт) нэг удаа гүйцэтгэж, спецификацитай нийцэж байгааг тодорхой, уншихад хялбар хэлбэрээр баталсан бөгөөд алдаа гарвал аль шилжилт эвдэрснийг шууд заадаг. Гэвч тест бүр зөвхөн бичигчийн санасан assert-ыг шалгадаг тул `hasCoin` талбарыг шалгаагүйгээс болж бүгд ногоон гарч, суулгасан алдааг алдсан. Инвариант шалгах (bounded model checker) нь "юуг assert хийх вэ" гэдгийг дараалал бүрээр биш, нэг удаа I1–I3 хэлбэрээр тодорхойлж, 4095 дарааллыг автоматаар шалгаад 196 зөрчил, хамгийн богино 2 алхамтай сөрөг жишээг олсон. Тиймээс загварын тест нь "зөв зан төлөвийн жишээ"-г, инвариант шалгалт нь "хэзээ ч болж болохгүй зүйл"-ийг хамгаалдаг, хоёулаа хэрэгтэй. Checker-ийн олсон сөрөг жишээг регресс тест болгосноор алдаа дахин гарвал энгийн unit тест шууд барина. TLA+ шиг багаж энэ лабын Хэсэг C-г "том" болгодог: төлөв, шилжилт, инвариантыг албан ёсны спецификацид бичээд TLC model checker нь гүн, эхлэлийн утгыг гараар сонгохгүйгээр хүрэх боломжтой БҮХ төлөвийг давхардалгүй хайж, сөрөг жишээг алхам алхмаар гаргадаг. Мөн зэрэгцээ (олон хэрэглэгч нэг машин) дуудлага, liveness шинж чанар (жишээ нь "зоос хийсэн бол эцэст нь бохь эсвэл зоосоо авна")-ыг шалгах боломжтой бөгөөд манай 30 мөрийн checker үүнийг хийж чадахгүй.