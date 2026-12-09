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
