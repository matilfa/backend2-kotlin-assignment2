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
- GET-anrop till "/bootstrap", vilket initierar databasen med data till vår applikation, och sedan visar vyn "seatBooking".

### Beskriv hur controllern samverkar med:
#### i. Modellen (Model):
__Svar__: Modellen håller data, och används för att kunna populera vyn dynamiskt. 
Typ som en ryggsäck som man fyller med visst innehåll som har bearbetats inne i applikationen, 
och som ska packas upp i vyn. 
I controllern "packar" man ryggsäcken, genom att lägga till attribut till modellen innehållande data, och fungerar som key-value pairs,
så att datan kan nås i vyn via attributets nyckel.
#### ii. Vyn (Thymeleaf):
__Svar__: Mer eller mindre en html-sida. Det är en representation av ett visuellt objekt, 
hur något är tänkt se ut, t.ex. en sidas "Home", "Profile", "About" och liknande. 
I Thymeleaf använder man html-templates för att strukturera vyn, och man fyller vyn med reaktiv data via modellen.
En controller returnerar dessa vyer till klienten, t.ex. från ett GET-anrop till "/" så returnerar MainController vyn "seatBooking".
#### iii. TheaterService och BookingService:
__Svar__: Service-klasser innehållande business-logik för applikationen. TheaterService har syftet att hantera/hålla koll på teaterns sittplatser,
och även att initiera sittplatserna med lämpliga värden. Den funktionaliteten uttnyttjas i MainControllerns "/bootstrap"
endpoint, där man hämtar sittplatserna (som blivit genererade och fyllda med lämpliga värden i TheaterService)
och sparar dessa i databasen. Även TheaterService.find(...) används i MainController.checkAvailability(...) 
för att hämta sittplats-objektet som användaren sökt efter.
BookingService är i sitt nuvarande tillstånd bara en representation av vad som antagligen är tänkt att kunna 
hantera bokningar av sittplatser i teatern. Dess metod isSeatFree(...) används i MainController.checkAvailability(...)
för att kontrollera om en sittplats är uppbokad eller ledig. För tillfället innehåller metoden ingen logik utan returnerar endast true.

### b. Förklara också vad som händer när användaren skickar formuläret för att kontrollera en plats.
__Svar__: I Vyn "seatBooking" är formuläret kopplat till ett modellattribut av typen CheckAvailabilityBackingBean som representerar formuläret
och kan bära sökningens data så att den kan processas backend. Formulärets submit-knapp är kopplat till /checkAvailability-endpointen i MainController,
så när användaren skickar formuläret innehåller modellattributet "bean" (CheckAvailabilityBackingBean) dom valda värdena.
Dessa värden används sedan i MainControllern för att först hämta ett Seat-objekt motsvarande den valda sittplatsen, från TheaterService.
Om Seat-objektet inte är null kontrollerar man om sittplatsen är ledig via BookingService.isSeatFree(Seat-objekt),
och sparar strängen "Available" som bean.result om sittplatsen är ledig, annars sparas "Unavailable". 
Om Seat-objektet är null, dvs att användaren på något sätt sökt efter en sittplats som inte finns i systemet, 
sparas istället strängen "Invalid row or seat number.". Eftersom bean-objektet redan är kopplat till modellen genom attributet,
behöver man inte uttryckligen spara bean-objektet i modellen igen. Därefter returnerar MainController vyn "seatBooking", 
som nu kommer kunna visa ett värde i p-elementet ``<p th:text="*{result}"></p>`` .

## 2. Kotlin jämfört med Java
### a. Vilka fördelar kan Kotlin erbjuda jämfört med Java när man utvecklar en Spring Boot-applikation?  Beskriv minst tre fördelar och ge exempel på hur de kan användas i projektet.
1. Mindre boilerplate-kod. Generellt sett är Kotlin "renare" än Java, utan alla getters och setters, standardkonstruktorer osv. 
Det ger mer lättläst och lättöverskådlig kod. När det gäller specifika fördelar just för utveckling av Spring Boot-applikationer, 
så är det även här mycket boilerplate-kod som man slipper, som t.ex. Entities tomma konstruktorer 
samt konstruktorer som behövs för autowiring till Dependency Injection. Exempel i vårt projekt: 
   - Seat-klassen är kort och överskådlig, utan onödiga konstruktorer, getters och setters.
   - MainController behöver ingen extra konstruktor för DI. När man lade till SeatRepository-membern behövde man bara lägga in den på ett ställe.
2. Nullsäkerhet. Att man explicit behöver tillåta typer att kunna innehålla nullvärden, och Kotlins inbyggda skydd mot metodanrop på nullable variabler
miskar risken för NullPointerExceptions. I Kotlin blir man tvungen att hantera om ett värde är null, medan Java tillåter att man glömmer, 
missar, eller tänker "jag tar det senare" (och sedan glömmer det) och därmed oftare orsakar buggar och att NullPointers kastas därav. 
    - I TheaterService.find(...) returnerar jag ett objekt av typen Seat?: 
   ~~~
   fun find(seatNum: Int, row: Char): Seat? {
        return seats.firstOrNull { it.seatRow == row && it.num == seatNum }
    }
   ~~~
   Det tvingar MainController-metoden checkAvailability(...) att hantera fallet då returvärdet är null,
och minskar risken för att NullPointer kastas (vilket ohanterat skulle ge 500 Internal Server Error till klienten).
3. Kotlin data classes. Det är visserligen inte använt ännu i projektet, men är väldigt fördelaktigt för 
just webbapplikationer, då ett perfekt användningsområde för detta vore DTO-klasser. 
När man ska returnera ett DTO till klienten är det optimalp med ett immutable objekt som bara är till för att 
hålla/transportera data. Kotlins data class är inte bara immutable, utan bakar in funktioner som toString(),
equals(), hashCode() och copy(), vilket ger praktisk funtionalitet ihop med fördelen att man slipper skriva implementationer själv.
    - Skulle exempelvis kunna användas till SeatDTO på följande sätt: 
   ~~~
   data class SeatDTO(
    val seatRow: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String,
    val available: Boolean
    )
    ~~~ 

