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
I Vyn "seatBooking" är formuläret kopplat till ett modellattribut av typen CheckAvailabilityBackingBean som representerar formuläret
och kan bära sökningens data så att den kan processas backend. Formulärets submit-knapp är kopplat till /checkAvailability-endpointen i MainController,
så när användaren skickar formuläret innehåller modellattributet "bean" (CheckAvailabilityBackingBean) dom valda värdena.
Dessa värden används sedan i MainControllern för att först hämta ett Seat-objekt motsvarande den valda sittplatsen, från TheaterService.
Om Seat-objektet inte är null kontrollerar man om sittplatsen är ledig via BookingService.isSeatFree(Seat-objekt),
och sparar strängen "Available" som bean.result om sittplatsen är ledig, annars sparas "Unavailable". 
Om Seat-objektet är null, dvs att användaren på något sätt sökt efter en sittplats som inte finns i systemet, 
sparas istället strängen "Invalid row or seat number.". Eftersom bean-objektet redan är kopplat till modellen genom attributet,
behöver man inte uttryckligen spara bean-objektet i modellen igen. Därefter returnerar MainController vyn "seatBooking", 
som nu kommer kunna visa ett värde i p-elementet ``<p th:text="*{result}"></p>`` .
