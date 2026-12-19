# Del 1: Kotlin och Spring Boot

## 1. MainController och Spring MVC

### a. Förklara syftet med MainController i applikationen.

__Svar__: MainController är en controller, dvs ett slags interface som tar emot anrop från klienten,
processar anropet och lotsar till rätt del av applikationen, kan man säga.
I vår väldigt enkla applikation har MainController syftet att behandla

- GET-anrop till domänens rotdestination ("/") där vyn
  "seatBooking" visas.
- POST-anrop till "/checkAvailability" som tar formulärdatan från klienten och söker efter motsvarande teaeterplats,
  för att se om den är obokad.
- GET-anrop till "/bootstrap", vilket initierar databasen med data till vår applikation, och sedan visar vyn "
  seatBooking".

### Beskriv hur controllern samverkar med:

#### i. Modellen (Model):

__Svar__: Modellen håller data, och används för att kunna populera vyn dynamiskt.
Typ som en ryggsäck som man fyller med visst innehåll som har bearbetats inne i applikationen,
och som ska packas upp i vyn.
I controllern "packar" man ryggsäcken, genom att lägga till attribut till modellen innehållande data, och fungerar som
key-value pairs,
så att datan kan nås i vyn via attributets nyckel.

#### ii. Vyn (Thymeleaf):

__Svar__: Mer eller mindre en html-sida. Det är en representation av ett visuellt objekt,
hur något är tänkt se ut, t.ex. en sidas "Home", "Profile", "About" och liknande.
I Thymeleaf använder man html-templates för att strukturera vyn, och man fyller vyn med reaktiv data via modellen.
En controller returnerar dessa vyer till klienten, t.ex. från ett GET-anrop till "/" så returnerar MainController vyn "
seatBooking".

#### iii. TheaterService och BookingService:

__Svar__: Service-klasser innehållande business-logik för applikationen. TheaterService har syftet att hantera/hålla
koll på teaterns sittplatser,
och även att initiera sittplatserna med lämpliga värden. Den funktionaliteten uttnyttjas i MainControllerns "/bootstrap"
endpoint, där man hämtar sittplatserna (som blivit genererade och fyllda med lämpliga värden i TheaterService)
och sparar dessa i databasen. Även TheaterService.find(...) används i MainController.checkAvailability(...)
för att hämta sittplats-objektet som användaren sökt efter.
BookingService är i sitt nuvarande tillstånd bara en representation av vad som antagligen är tänkt att kunna
hantera bokningar av sittplatser i teatern. Dess metod isSeatFree(...) används i MainController.checkAvailability(...)
för att kontrollera om en sittplats är uppbokad eller ledig. För tillfället innehåller metoden ingen logik utan
returnerar endast true.

### b. Förklara också vad som händer när användaren skickar formuläret för att kontrollera en plats.

__Svar__: I Vyn "seatBooking" är formuläret kopplat till ett modellattribut av typen CheckAvailabilityBackingBean som
representerar formuläret
och kan bära sökningens data så att den kan processas backend. Formulärets submit-knapp är kopplat till
/checkAvailability-endpointen i MainController,
så när användaren skickar formuläret innehåller modellattributet "bean" (CheckAvailabilityBackingBean) dom valda
värdena.
Dessa värden används sedan i MainControllern för att först hämta ett Seat-objekt motsvarande den valda sittplatsen, från
TheaterService.
Om Seat-objektet inte är null kontrollerar man om sittplatsen är ledig via BookingService.isSeatFree(Seat-objekt),
och sparar strängen "Available" som bean.result om sittplatsen är ledig, annars sparas "Unavailable".
Om Seat-objektet är null, dvs att användaren på något sätt sökt efter en sittplats som inte finns i systemet,
sparas istället strängen "Invalid row or seat number.". Eftersom bean-objektet redan är kopplat till modellen genom
attributet,
behöver man inte uttryckligen spara bean-objektet i modellen igen. Därefter returnerar MainController vyn "seatBooking",
som nu kommer kunna visa ett värde i p-elementet ``<p th:text="*{result}"></p>`` .

## 2. Kotlin jämfört med Java

### a. Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en Spring Boot-applikation? Beskriv minst tre fördelar och ge exempel på hur de kan användas i projektet.

__Svar__:

1. Mindre boilerplate-kod. Generellt sett är Kotlin "renare" än Java, utan alla getters och setters,
   standardkonstruktorer osv.
   Det ger mer lättläst och lättöverskådlig kod. När det gäller specifika fördelar just för utveckling av Spring
   Boot-applikationer,
   så är det även här mycket boilerplate-kod som man slipper, som t.ex. Entities tomma konstruktorer
   samt konstruktorer som behövs för autowiring till Dependency Injection. Exempel i vårt projekt:
    - Seat-klassen är kort och överskådlig, utan onödiga konstruktorer, getters och setters.
    - MainController behöver ingen extra konstruktor för DI. När man lade till SeatRepository-membern behövde man bara
      lägga in den på ett ställe.
2. Nullsäkerhet. Att man explicit behöver tillåta typer att kunna innehålla nullvärden, och Kotlins inbyggda skydd mot
   metodanrop på nullable variabler
   miskar risken för NullPointerExceptions. I Kotlin blir man tvungen att hantera om ett värde är null, medan Java
   tillåter att man glömmer,
   missar, eller tänker "jag tar det senare" (och sedan glömmer det) och därmed oftare orsakar buggar och att
   NullPointers kastas därav.
    - I TheaterService.find(...) returnerar jag ett objekt av typen Seat?:
   ~~~
   fun find(seatNum: Int, row: Char): Seat? {
        return seats.firstOrNull { it.seatRow == row && it.num == seatNum }
    }
   ~~~
   Det tvingar MainController-metoden checkAvailability(...) att hantera fallet då returvärdet är null,
   och minskar risken för att NullPointer kastas (vilket ohanterat skulle ge 500 Internal Server Error till klienten).
3. Kotlin data classes. Det är visserligen inte använt ännu i projektet, men är gissningsvis fördelaktigt för
   just webbapplikationer, då ett perfekt användningsområde för detta vore DTO-klasser.
   När man ska returnera ett DTO till klienten är det lämpligt med ett objekt som bara är till för att
   hålla/transportera data bestående av fält som är okej att visa för användaren.
   Kotlins data class är tänkt att just hålla och representera data. Objektet identifieras efter den datan det
   innehåller, snarare än instansens identitet. Det visas exempelvis i dom inbakade funktionerna, som toString(),
   equals(), hashCode() och copy().
   Inte minst equals(), som jämför objektets data för att hitta equalities, istället för dess referens.
    - En data class skulle exempelvis kunna användas till SeatDTO på följande sätt:
   ~~~
   data class SeatDTO(
    val seatRow: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String,
    val available: Boolean
    )
    ~~~ 

## 3. Förbättra find()-funktionen

### a. Vilket problem kan uppstå med den ursprungliga implementationen om den efterfrågade platsen inte finns?

__Svar__: Om find() skulle returnerat Seat och innehållit t.ex. ``return seats.first //etc...``
betyder det att metoden skulle ha kastat ett ``NoSuchElementException`` om sökparametrarna var inkorrekta
eller och man söker efter en sittplats som inte finns i vårt system. Då blir man tvungen att ha en try-catch
för detta specifika fall i controllern (vilket blir lite bökigare än om man bara hanterar det sannolika fallet "inga
sökträffar",
som trots allt inte bör anses vara ett fel/undantag, utan snarare fullt möjligt).

### b: Skriv om funktionen så att den kan hantera situationen där platsen inte finns.

### c. Funktionen ska nu kunna returnera null. Vilka andra delar av koden påverkas av att funktionens returtyp ändras?

__Svar__: MainController.checkAvailability(...) blir tvungen att hantera att returvärdet kan vara null.
Med den nuvarande bristen på riktig implementation av bookingService.isSeatFree(...) så spelar det visserligen ingen
roll
om man skickar in ett nullvärde som argument, men om funktionen hade riktig implementation så
skulle den potentiellt kunna kasta ett undantag pga detta.
Med returtypen Seat? så kan controllern dessutom nu på ett smidigt sätt spara ett felmeddelande som resultat vid null.

### d. . Visa hur den berörda koden i MainController behöver uppdateras så att applikationen kan hantera både situationen där platsen finns och situationen där den inte finns. Redovisa den förbättrade funktionen och den berörda controller-koden i answers.md.

__Svar__: I MainController.checkAvailability(...):

~~~
@PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabilityBackingBean, model: Model): String {
        val seat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)
        bookingService.isSeatFree(seat)
        bean.result = seat?.let {
            if (bookingService.isSeatFree(it)) "Available" else "Unavailable"
        } ?: "Invalid row or seat number."

        return "seatBooking"
    }
~~~

I TheaterService.find(...):

~~~
fun find(seatNum: Int, row: Char): Seat? {
        return seats.firstOrNull { it.seatRow == row && it.num == seatNum }
    }
~~~

# Del 2: Kotlin JPA övningar

## 1. Seat och SeatRepository

### a. Förklara rollen av Seat-entiteten och SeatRepository i applikationen. Hur interagerar de med Hibernate?

__Svar__: Seat-entiteten är en klass som representerar en sittplats i teatern,
och mappas av Hibernate till motsvarande tabell ("seats") i databasen.
SeatRepository är ett interface som implementerar JpaRepository-interfacet,
och är det lagret i vår applikation som är närmast databasen. Där deklareras metoder för att utföra
databasoperationer, vars konkreta implementation automatiskt genereras av Spring Data JPA.
Hibernate är den konkreta JPA-implementationen som utför ORM-operationerna. Med hjälp av annotationer som
@Entity, @Table, @field:Id m.fl. kan vi tala om för Hibernate hur den ska mappa våra klasser till databastabeller,
så att den kan generera korrekt SQL.

### b. Beskriv hur de samverkar med Hibernate och databasen.

__Svar__: Seat blir mappad av Hibernate, som guidas av annotationerna i klassen för att kunna generera SQL till queries
som skickas till databasen via metoder som deklarerats i SeatRepository. Hibernate kan i många fall själv automatiskt
skapa korrekta databas-queries baserat på metodnamn (t.ex. "findBySeatRow"),
men kan också tolka JPQL eller HQL i annotationer till metoderna och omvandla till SQL som skickas till databasen.

## 2. Nullsäkerhet i Kotlin och JPA

### Hur fungerar nullsäkerhet i Kotlin? Förklara särskilt:

- Skillnaden mellan en nullable och en non-nullable variabel.
- Varför ett databasgenererat ID kan behöva vara nullable i en JPA-entitet.
- Hur man kan hantera ett värde som eventuellt är null.

_Ge exempel från projektet._

__Svar__: I Kotlin är variabler non-nullable som standard, och kan då inte innehålla null.
Språket är designat så för att minska risken för NullPointerExceptions, så långt det går.
För att en variabel ska kunna innehålla null (nullable) måste man explicit markera den med `?`
alltså t.ex. `val seat: Seat?`, eller `var id: Long?`. Utan `?` får man kompilatorfel om vi
försöker sätta null som värde, och med `?` så blir kompilatorn medveten om att en variabel kan innehålla null,
och varnar/ger fel om man försöker anropa en metod på den variabeln, utan att hantera möjligheten för null.
Det är därför man uttryckligen behöver markera vår entitets id-property med typen Long?,
eftersom man oftast vill att databasen sätter ett autoinkrementerat ID-värde när vi ska spara
ett nytt objekt i databasen. Då kan inte objektet ha ett ID-värde redan, utan det behöver vara null.

Det finns olika sätt att hantera nullable variabler i Kotlin, men särskilt smidigt är Safe call-operatorn `?.`.
Ett exempel från projektet:

~~~
//...
bean.result = seat?.let {
            if (bookingService.isSeatFree(it)) "Available" else "Unavailable"
        } ?: "Invalid row or seat number."
//...
~~~

Här använder jag Safe call-operatorn på variabeln `seat`. Om variabeln skulle innehålla null
kommer Kotlin inte göra metodanropet. Om den däremot har ett värde går den vidare och i det här
fallet körs let-blocket, där jag kan använda `seat` och med säkerhet veta att den har ett värde som inte är null.
Andra sätt man kan hantera potentiella null-värden är med if-satser eller Non-null asserted-operatorn `!!`.
Den sistnämnda är dock riskabel att använda, så man måste vara 100% säker på att värdet omöjligt kan vara null.

## 3. Skapa initial data

Vad gör funktionen createInitialData() i MainController?
Beskriv steg för steg:

- Varifrån kommer informationen om platserna?
- Vad gör seatRepository.saveAll()?
- Hur sparas informationen i databasen?
- Vad händer när funktionen anropar homePage(model)?

__Svar__:

- Informationen om platserna hämtas från TheaterService, som initierar en lista med Seat-objekt
  i sin konstruktor. Listan är lagrad i variabeln hiddenSeats, och genom att anropa gettern theaterService.seats
  som returnerar en immutable lista från hiddenSeats, får vi den genererade datan om sittplatserna.
- Funktionen seatRepository.saveAll() kommer inbyggt i Spring Data JPA. Den tar en samling (Iterable)
  entities som argument och sparar alla dessa i databasen.
- Hibernate mappar objekten till motsvarande SQL INSERT query, vilket skickas till databasen via JDBC
- När sedan homePage(model) anropas, fungerar det som ett vanligt metodanrop, dvs metoden homePage() körs
  (vilken i sin tur lägger till ett attribut till modellen och visar vyn "seatBooking").

## 4. Hämta platser från databasen

- Skriv ett exempel på en metod i SeatRepository som hämtar alla platser i en viss rad, till exempel rad A.
- Förklara också hur Spring Data JPA vet vilken fråga som ska köras utifrån metodens namn.

__Svar__:

- Exempel på metod som hämtar alla platser i en viss rad:

`fun findAllBySeatRow(seatRow: Char): MutableList<Seat>`

- Spring Data JPA kan tolka utifrån metodnamnet vilken typ av SQL query den ska skapa.
  Utifrån den ovannämnda exempelmetoden ser Spring Data JPA att den ska jämföra på databaskolumnen
  `seat_row` mot det angivna argumentet, för att hitta alla matchningar och returnera resultatet som en MutableList.
  Om man inte formulerar ett metodnamn i repositoryt i den standarden som JPA förväntar sig,
  eller om man gör mer komplexa operationer med joins t.ex. behöver man hjälpa JPA genom att använda
  `@Query` ihop med lämplig JPQL.

## 5. Vanlig klass eller data class?

I JPA-övningen använder vi en vanlig Kotlin-klass för Seat i stället för en data class.
Förklara varför en vanlig klass ofta är ett bättre val för JPA-entiteter.
Nämn minst två egenskaper hos Kotlin data class som kan skapa problem när klassen används som en JPA-entitet.

__Svar__:

1. Kotlins data classes får automatiskt genererade equals() och hashCode(), som fungerar annorlunda mot dom
   motsvarande metoderna i en vanlig klass. En data class equals() jämför inte objektreferensen, utan datainnehållet.
   Med andra ord kommer två olika dataobjekt, vars datainnehåll är identisk anses vara equal genom en data class
   equals().
   Likaså baseras hashCode() på egenskaperna definierade i dataklassen (i primärkonstruktorn).
   Detta kan orsaka problem med JPA-entiteter. T.ex. kan ett objekt av en data class ha ett initialt
   värde på datainnehållet, vilket ger en hashkod baserat på det tillståndet. Om det tillståndet ändras senare
   (t.ex. att objektet får ett ID efter att ha sparats i databasen) kommer det då ha en annan hashkod,
   vilket kan stöka till det för funktioner som beror på objektets hashCode(). Även objektjämförelse med en data class
   equals() kan orsaka problem och strula till det i onödan.
2. Den genererade metoden copy() i en data class skulle potentiellt kunna orsaka problem, om man tror
   att en kopia skapad från copy() skulle ha någon koppling/referens till ursprungsobjektet.
3. Eftersom dataklassens equals() jämför genom klassens properties, betyder det att om man försöker
   jämföra på ett Hibernate proxyobjekt som laddas Lazy, så har proxyn kanske inte fått något värde på
   alla properties ännu, och då måste Lazy loading triggas i onödan. Hela funktionaliteten med Hibernates proxyer
   fungerar mest optimalt med vanliga klasser - en jämförelse på en data class proxy kan potentiellt få oväntade
   resultat.

## 6. Databasgenererade ID:n

I Seat-entiteten används @Id och @GeneratedValue.

Förklara:

1. Vad dessa annoteringar gör.
2. När ID:t får sitt värde.
3. Varför ID-fältet kan deklareras som Long? och få startvärdet null.

__Svar__:

1. Dom talar om för Hibernate vilken property som är entitetens ID/primary key (`@Id`),
   och på vilket sätt detta ID ska få ett genererat värde (`@GeneratedValue`).
2. ID:t får sitt värde i databasen. Beroende på vilken databas man använder hanteras det olika, men vanligast
   är någon form av autoinkrementerat ID. Innan entiteten har sparats i databasen är således värdet på ID null.
3. Som sagt, innan en entitet sparas i databasen behöver värdet på ID vara null när man använder `@GeneratedValue`,
   som säger att värdet kommer sättas i databasen. För att tillåta null som värde behöver typen deklareras som nullable,
   dvs som Long?.