# Лаб 12 — Загварт суурилсан тест ба мини model checker

- Овог нэр: Номунзаяа
- Оюутны код: B232270804
- Хичээл: F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

## Орчин

```
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.33.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## A. FSM диаграм (Mermaid)

Бохь зарагч машины спецификаци (`GumballMachine.java`-ийн толгой тайлбар) дээр үндэслэсэн төлөвийн диаграм. Шошго нь `event [guard] / activity (буцаах утга)` хэлбэртэй. Нийт 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) ба эхлэлийн 2 шилжилт. Өөр рүүгээ буцах (үл тоомсорлогдох) шилжилтүүд нь төлөв бүрт нэг гогцоон дээр мөр мөрөөр бичигдсэн, учир нь Mermaid нэг төлөв дээрх олон тусдаа гогцоог давхцуулж зурдаг.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignored (false)<br/>turnCrank / ignored (false)<br/>refill(n) [n > 0] / gumballs += n (true)

    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense (true)
    READY --> READY : insertCoin / extra coin returned (false)<br/>refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT --> SOLD_OUT : insertCoin / coin returned (false)<br/>ejectCoin / ignored (false)<br/>turnCrank / ignored (false)
```

`refill(n)` нь `n <= 0` үед аль ч төлөвт юу ч өөрчлөхгүй, `false` буцаана (13 шилжилтийн гадна, нэг мөрөөр тэмдэглэв).

## B. Шилжилтийн 100% хамралттай тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| E1 | Эхлэл | new GumballMachine(n) | n > 0 | IDLE | new_positiveGumballs_startsIdle |
| E2 | Эхлэл | new GumballMachine(n) | n == 0 | SOLD_OUT | new_zeroGumballs_startsSoldOut |
| 1 | IDLE | insertCoin | — | READY | idle_insertCoin_goesReady |
| 2 | IDLE | ejectCoin | — | IDLE | idle_ejectCoin_ignored |
| 3 | IDLE | turnCrank | — | IDLE | idle_turnCrank_ignored |
| 4 | IDLE | refill(n) | n > 0 | IDLE | idle_refill_addsGumballsStaysIdle |
| 5 | READY | insertCoin | — | READY | ready_insertCoin_ignored |
| 6 | READY | ejectCoin | — | IDLE | ready_ejectCoin_goesIdle |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | ready_turnCrank_manyLeft_dispensesAndGoesIdle |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | ready_turnCrank_lastGumball_dispensesAndGoesSoldOut |
| 9 | READY | refill(n) | n > 0 | READY | ready_refill_addsGumballsStaysReady |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | soldOut_insertCoin_ignored |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | soldOut_ejectCoin_ignored |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | soldOut_turnCrank_ignored |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | soldOut_refill_goesIdle |
| Нэмэлт | IDLE | refill(n) | n <= 0 | IDLE | refill_nonPositive_ignored |

### Тестийн үр дүн

- Үндсэн шилжилт: 13/13 (100%).
- Эхлэлийн шилжилт: 2/2.
- Нэмэлт тест: 1.
- Tests run: 16, Failures: 0, Errors: 0, Skipped: 0.
- BUILD SUCCESS.
- Бүтэн гаралт: [mvn-test-B.txt](results/mvn-test-B.txt).

### Юу баталсан, юу баталж чадаагүй вэ?

Бүх 16 тест амжилттай ажилласан нь сонгосон оролтуудын хувьд шилжилт бүрийн шалгасан үр дүн спецификацитай тохирч байгааг харуулж байна. Гэвч шилжилтийн 100% хамралт нь event-үүдийн бүх боломжит дараалал болон машины бүх инвариант зөв байгааг батлахгүй. Иймээс далд алдаа үлдсэн байх боломжтой бөгөөд үүнийг дараагийн хэсэгт model checker ашиглан шалгана.

## C. Мини bounded model checker

ExplorerTest.java нь insertCoin, ejectCoin, turnCrank, refill(2) гэсэн 4 event-ийн боломжит бүх дарааллыг 0-5 гүнд шалгана. Эхний бохины тоог 0, 1, 3 гэж сонгосон бөгөөд iterative deepening аргаар гүнийг өсгөж хайсан.

### Шалгасан инвариантууд

- I1: gumballs >= 0
- I2: state == SOLD_OUT <=> gumballs == 0
- I3: hasCoin == true <=> state == READY

### Checker-ийн үр дүн

- Шалгасан нийт дараалал: 4095
- Зөрчилтэй дараалал: 196
- Зөрчилгүй дараалал: 3899
- Tests run: 1, Failures: 1, Errors: 0.
- BUILD FAILURE (хүлээгдэж байсан үр дүн).
- Бүтэн гаралт: [checker-bug.txt](results/checker-bug.txt).

### Хамгийн богино сөрөг жишээ

- Эхний бохины тоо: 1
- Дараалал: insertCoin -> turnCrank
- Дарааллын урт: 2
- Эцсийн төлөв: SOLD_OUT
- gumballs = 0
- hasCoin = true
- Зөрчигдсөн инвариант: I3

Сүүлийн бохийг гаргасны дараа машин SOLD_OUT төлөвт шилжсэн боловч hasCoin талбар true хэвээр үлдсэн. Энэ нь зөвхөн READY төлөвт зоостой байх ёстой гэсэн I3 инвариантыг зөрчиж байна.

### Хэсэг B яагаад алдааг илрүүлээгүй вэ?

Хэсэг B-ийн ready_turnCrank_lastGumball_dispensesAndGoesSoldOut тест нь буцаах утга, очих төлөв, үлдэгдэл болон гаргасан бохины тоог шалгасан боловч hasCoin талбарыг шалгаагүй. Иймээс шилжилтийн 100% хамралттай байсан ч уг алдааг илрүүлээгүй. Харин model checker бүх богино дарааллын төгсгөлд I1-I3 инвариантуудыг шалгаснаар далд алдааг илрүүлсэн.

## D. Алдааг засах ба дахин баталгаажуулах

### D1. Регресс тест — RED

Model checker-ийн олсон хамгийн богино сөрөг жишээ болох insertCoin -> turnCrank дарааллыг regression_lastGumball_clearsCoin нэртэй JUnit тест болгон нэмсэн.

Уг тест нь нэг бохьтой машинаас сүүлийн бохийг гаргасны дараа SOLD_OUT төлөвт шилжиж, hasCoin нь false болсон эсэхийг шалгана.

Засварын өмнөх үр дүн:

- Tests run: 17, Failures: 1, Errors: 0, Skipped: 0.
- Амжилттай тест: 16.
- Унасан тест: regression_lastGumball_clearsCoin.
- Хүлээгдэж буй утга: false.
- Бодит утга: true.
- Зөрчигдсөн инвариант: I3.
- BUILD FAILURE.
- Бүтэн гаралт: [mvn-test-regression-red.txt](results/mvn-test-regression-red.txt).

Регресс тест нь алдааг дахин үүсгэж чадсан. Энэ шатанд үндсэн кодыг өөрчлөөгүй.

### D2. Алдааг засах — GREEN

Алдааны шалтгаан нь turnCrank() методын сүүлийн бохийг гаргах үед SOLD_OUT төлөвт шилжих хэсэгт hasCoin талбарыг false болгоогүй явдал байв.

### Засварын diff

```diff
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

Энэхүү нэг мөрийн засвараар сүүлийн бохийг гаргасны дараа зоосны төлөв зөв шинэчлэгдэж, I3 инвариант хангагдсан.

### Засварын өмнөх ба дараах үр дүн

| Үзүүлэлт | Засварын өмнө | Засварын дараа |
|---|---|---|
| Шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Регресс тест | FAIL | PASS |
| Model checker | FAIL | PASS |
| Нийт JUnit тест | 18 | 18 |
| Амжилттай тест | 16 | 18 |
| Унасан тест | 2 | 0 |
| Build | FAILURE | SUCCESS |

### Эцсийн үр дүн

- Checked sequences: 4095
- Violating sequences: 0
- Shortest counterexample: null
- Tests run: 18, Failures: 0, Errors: 0, Skipped: 0.
- BUILD SUCCESS.

Гаралтын файлууд:

- [checker-clean.txt](results/checker-clean.txt)
- [mvn-test-final.txt](results/mvn-test-final.txt)

### Гүн 5 хүртэл зөрчилгүй гэдэг нь бүрэн баталгаа мөн үү?

Гүн 5 хүртэл зөрчилгүй байгаа нь шалгасан 4095 гүйцэтгэлийн хувьд I1-I3 инвариантууд хангагдсаныг харуулж байгаа боловч программ бүрэн алдаагүй гэсэн баталгаа биш. Учир нь шалгалт зөвхөн 0, 1, 3 гэсэн эхний утгууд, дөрвөн event болон 0-5 урттай дарааллаар хязгаарлагдсан. Илүү урт дараалал, бусад оролтын утга болон шалгаагүй шинж чанаруудад алдаа байх боломжтой.

## Дүгнэлт

Энэхүү лабораторийн ажлаар загварт суурилсан тест болон инвариант шалгалтын ялгааг практикт судалсан. FSM диаграм ашиглан машины 13 үндсэн шилжилтийг тодорхойлж, шилжилтийн 100% хамралттай тестүүдийг боловсруулсан. Бүх 16 тест амжилттай ажилласан боловч энэ нь программын бүх шинж чанар зөв гэсэн баталгаа болж чадаагүй. Bounded model checker ашиглан 4095 гүйцэтгэлийг шалгахад 196 зөрчил илэрч, хамгийн богино сөрөг жишээ нь хоёр event-ээс бүрдэж байв. Регресс тестээр уг алдааг дахин үүсгэж, үндсэн кодод нэг мөрийн засвар хийснээр бүх 18 тест амжилттай ажиллаж, шалгасан дарааллын зөрчил 0 болсон. Загварт суурилсан тест нь тодорхой шилжилтийн үр дүнг шалгадаг бол инвариант шалгалт нь олон боломжит төлөв болон дараалалд системийн шинж чанар хадгалагдаж байгаа эсэхийг шалгадаг. TLA+ болон түүний TLC model checker нь энэ лабораторийн Хэсэг C-ийн санааг өргөжүүлж, илүү нарийн төвөгтэй системийн формаль загвар, боломжит төлөвүүд, safety болон liveness шинж чанаруудыг шалгах боломж олгодог. Иймээс тест болон формаль баталгаажуулалтыг хослуулан ашиглах нь программ хангамжийн найдвартай байдал, чанарыг сайжруулахад чухал ач холбогдолтой.
