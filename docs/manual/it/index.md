# Manuale utente

Benvenuti nel manuale utente di Raccoon for Friendica! Questa pagina contiene una spiegazione
delle principali funzionalità dell'app e intende essere una guida il più possibile esaustiva a tutto
ciò che puoi (o non puoi) fare dall'app.

## Introduzione

**Friendica** è una piattaforma social e, in quanto tale, ha tutte le funzionalità che ci si aspetta
da un software di questo tipo, in particolare permette di:

- visualizzare la timeline dei post creati da altri utenti;
- seguire un hashtag e visualizzare tutti i post che lo contengono;
- creare nuovi post di primo livello o risposte a post di altri, o pianificarne la pubblicazione
  per un secondo momento (e modificare/eliminare i tuoi post);
- reagire con "mi piace" (o "non mi piace") ai post;
- salvare un post nei segnalibri;
- ricondividere un post;
- seguire/smettere di seguire altri utenti, visualizzare il loro profilo e iscriversi per ricevere
  notifiche sulla loro attività;
- modificare il tuo profilo e accettare/rifiutare le richieste di essere seguito;
- creare i feed personalizzati;
- visualizzare gli hashtag, post o link di tendenza (e i suggerimenti su chi seguire);
- effettuare una ricerca globale su hashtag, post o utenti;
- disattivare o bloccare gli utenti per filtrare i contenuti indesiderati (e annullare tutte queste
  azioni);
- segnalare post e utenti agli amministratori, ecc.

Oltre a ciò, Friendica può vantare una serie di caratteristiche interessanti che lo distinguono da
altre piattaforme federate simili:

- permette di pubblicare post lunghi e formattati (con una sintassi basata su BBCode) e aggiungere
  un titolo o uno spoiler per ogni post;
- supporta le entità "gruppo" di ActivityPub, ovvero tipi speciali di account che ricondividono
  automaticamente tutti i contenuti dove sono menzionati agli abbonati e si comportano in maniera
  simile a quella di un forum;
- implementa il concetto di gruppi definiti dall'utente o _cerchie_, che possono essere utilizzati
  anche come destinatari per la pubblicazione (in uscita) e non solo come timeline personalizzate
  (in ingresso);
- messaggi diretti: permette di inviare direttamente un messaggio a uno degli utenti che segui e
  avere una conversazione privata;
- galleria foto: permette di caricare foto e organizzarle in album, inoltre puoi inserire gli
  allegati facilmente nei tuoi post selezionandoli dal catalogo;
- calendario eventi: permette di creare eventi e renderli visibili ai tuoi seguaci oppure
  visualizzare gli eventi che sono stati condivisi con te;
- supporta la citazione di post all'interno di altri post (ovvero il _cross-posting_);
- permette di importare feed RSS in modo da poterli seguire come account normali e ricondividere
  i loro post;
- permette di delegare la gestione di un account a uno o più altri account e creare in modo molto
  semplice degli account indipendenti associati al tuo;
- e, ovviamente, [molto altro ancora](https://friendi.ca/about/features).

È possibile accedere a tutte queste funzionalità utilizzando l'interfaccia web ufficiale, tuttavia
sono disponibili (per molte di queste) anche una serie di API pubbliche che possono essere
richiamate da app di terze parti.

Questo è esattamente quello che fa Raccoon: utilizza le API per creare un client multipiattaforma
per Android e Desktop (JVM/Linux), con supporto sperimentale per iOS. Dal momento che utilizza
(principalmente) le API Mastodon esposte dal backend, l'app è compatibile anche con le istanze
Mastodon e derivate (le funzionalità specifiche di Friendica, come il calendario o i messaggi
diretti, non verranno visualizzate).

!!! warning "Disclaimer: funzionalità non implementate"

    Le seguenti funzionalità sono implementate parzialmente o non sono implementate a causa della
    mancanza di supporto a client di terze parti:

    - creazione eventi nel calendario;
    - partecipazione ai sondaggi su Friendica (creazione e voto nei sondaggi sono invece supportati
      su Mastodon e derivati compatibili);
    - creazione o eliminazione dell'account direttamente dall'app (dove disponibile sono presenti
      scorciatoie verso le pagine web di registrazione ed eliminazione dell'istanza);
    - delega gestione ad altri utenti o accesso ad account delegati;
    - ricondivisione dei post importati da feed RSS;
    - ricondivisione automatica dei post degli utenti seguiti;
    - strumenti di moderazione per amministratori (accesso a segnalazioni ricevute, eliminazione
      contenuti, ban utenti, ecc.).

    Per accedere a tali funzionalità sarà necessario utilizzare l'interfaccia web, ad eccezione dei
    sondaggi su Friendica che non sono ancora supportati via API (si tratta di
    un [problema](https://github.com/friendica/friendica/issues/11093) noto).

    Questo avviso non significa in assoluto che queste funzioni non saranno mai supportate. Ad esempio,
    all'inizio l'app non era in grado di mostrare le immagini inserite all'interno del corpo dei post,
    ma gli sviluppatori del backend hanno fatto un lavoro straordinario e hanno modificato la risposta
    dell'API in modo da permettere a qualsiasi app (non solo Raccoon!) di visualizzarle correttamente.

## Struttura generale della UI

L'interfaccia utente dell'applicazione si adatta alle dimensioni dello schermo (schermi compatti su
mobile rispetto a schermi ampi su tablet e desktop) ed è divisa in tre parti principali:

- il menu laterale di navigazione:
  - su schermi compatti, un cassetto di navigazione a comparsa (accessibile dall'icona hamburger
    nell'angolo in alto a sinistra o con uno swipe da sinistra a destra): se hai effettuato
    l'accesso mostra il tuo nome utente e l'istanza cui sei connesso (un tap sull'intestazione apre
    il tuo [profilo](#profilo)) oppure, in modalità anonima, mostra semplicemente il nome
    dell'istanza — seguito da una serie di scorciatoie verso le sezioni secondarie dell'app (es. le
    impostazioni, le cerchie o le informazioni sull'istanza attuale);
  - su schermi ampi (tablet e desktop), un menu laterale permanente richiudibile che sostituisce la
    barra di navigazione inferiore e offre accesso diretto sia alle sezioni principali che a quelle
    secondarie;
- la barra di navigazione inferiore (solo su schermi compatti), con le scorciatoie per le sezioni
  più importanti dell'app (Timeline, Esplora, Notifiche e Profilo), visibile solo nelle schermate di
  primo livello;
- il contenuto principale, solitamente strutturato nel seguente modo:
  - barra superiore contenente:
    - icona di navigazione (hamburger o pulsante Indietro) nell'angolo a sinistra;
    - il titolo della schermata;
    - (opzionale) una o più azioni nell'angolo a destra o il menu a scomparsa "⋮" (su schermi ampi,
      le azioni principali che su mobile compaiono come pulsanti flottanti vengono spostate nella
      barra superiore);
  - il contenuto della schermata (su schermi ampi, le schermate elenco-dettaglio come timeline e
    dettaglio post o cerchie e relativi membri possono essere affiancate in un layout a due
    pannelli);
  - una barra inferiore (opzionale, ad esempio gli strumenti di formattazione e/o un campo di
    inserimento testo).

Tutti i componenti utilizzati provengono dal design system [Material 3](https://m3.material.io/).

## Timeline

La sezione Timeline contiene una serie di post che appartengono a uno degli elenchi predefiniti
o personalizzati.

Esistono tre tipi di elenchi predefiniti:

- **Locale** (ovvero post che sono stati creati o ricondivisi sull'istanza a cui sei connesso);
- **Tutti** (ovvero post provenienti dalla tua istanza più tutte le istanze federate);
- **Iscrizioni** (solo se hai effettuato l'accesso: post creati o ricondivisi dagli account che stai
  seguendo oppure contenenti uno o più hashtag che stai seguendo).

Gli elenchi personalizzati, d'altra parte, possono essere:

- una delle [liste definite da te](#cerchie);
- un canale, ovvero le aggregazioni predefinite come "Per te", "Scopri", "Seguaci", "Immagini", ecc.
  (specifico di Friendica);
- uno dei gruppi che segui (specifico di Friendica).

Puoi personalizzare quali feed compaiono nel selettore della timeline e il loro ordine da
**Configura tipi feed** nelle [impostazioni dell'applicazione](#impostazioni-applicazione).

Ogni elemento nella timeline ha la seguente struttura:

- indicazione di ricondivisione o risposta (l'utente che ha ricondiviso e l'autore del post
  originale);
- autore del post (immagine profilo, nome visualizzato, nome utente e indicazione opzionale della
  piattaforma di origine);
- data di creazione;
- titolo (solo sui tipi di istanze che lo permettono, ad es. Friendica o Lemmy);
- testo dello spoiler (opzionale);
- contenuto testuale (visibile senza spoiler o quando lo spoiler è espanso);
- allegati (immagini, video, lettore audio o sondaggi — interattivi su Mastodon e derivati, in sola
  lettura su Friendica);
- post citato (se il post cita un altro post, un tap sulla citazione incorporata ne apre il
  dettaglio);
- scheda di anteprima (contenuto aggiuntivo o URL esterno).

Se un post contiene degli hashtag sarà possibile aprire per ognuno di essi
l'[elenco dei post che lo contengono](#elenco-post-contenenti-un-hashtag), se invece
contiene delle menzioni sarà possibile aprire la schermata [profilo](#profilo-utente) corrispondente.

Utilizzando i pulsanti presenti nella parte inferiore è possibile effettuare le seguenti
interazioni sul post:

- creare un post di risposta;
- ricondividerlo (boost — viene mostrata una richiesta di conferma quando si ricondivide un post
  datato);
- aggiungerlo ai preferiti;
- mettere "non mi piace" (solo su Friendica);
- aggiungerlo ai segnalibri;

e visualizzare il numero di risposte, ricondivisioni, preferiti e se il post è presente nei tuoi
segnalibri o meno.

Infine, a partire da ogni post è possibile:

- accedere al [profilo](#profilo-utente) di tutti gli utenti coinvolti (autore, autore della
  ricondivisione o autore originale);
- entrare nella schermata di [dettaglio post](#dettaglio-post);
- aprire il menu di azione a scomparsa per:
  - condividerlo tramite il meccanismo del sistema;
  - aprirlo nel browser;
  - copiare il suo URL negli appunti;
  - copiare il titolo e il contenuto negli appunti;
  - silenziare l'autore a tempo indeterminato o per un periodo di tempo limitato;
  - bloccare l'autore;
  - segnalare il post o il suo autore agli amministratori per la moderazione;
  - citarlo (cross-post su Friendica oppure citazione nativa su Mastodon e backend compatibili, nel
    rispetto della politica di citazione del post);
  - fissarlo o rimuoverlo dai post fissati sul proprio profilo (solo se l'autore sei tu);
  - aprire una schermata "Dettagli" con il codice sorgente e una serie di informazioni aggiuntive;
  - modificarlo o cancellarlo (solo se l'autore sei tu);
  - tradurre il contenuto del post se è in una lingua diversa da quella attuale (usando il servizio
    integrato nell'istanza oppure un server LibreTranslate configurato nelle
    [impostazioni dell'applicazione](#impostazioni-applicazione), con la possibilità di tornare al
    testo originale);
  - aggiungere una [scorciatoia](#scorciatoie) all'istanza cui appartiene (se diversa da quella
    attuale).

<div style="text-align: center;">
  <img width="310" alt="timeline screen" src="../images/timeline.png" />
  <img width="310" alt="timeline with mute user dialog" src="../images/mute_bottom_sheet.png" />
</div>

## Dettaglio post

Questa schermata permette di visualizzare un post nel suo contesto (ovvero tutti i post
precedenti fino a quello radice da cui si è originata la conversazione e tutte le risposte
ricevute).

Inoltre, è possibile visualizzare il conteggio di ricondivisioni, preferiti e citazioni, nonché
aprire l'elenco degli utenti che hanno ricondiviso il post o lo hanno aggiunto ai preferiti.

Comunque, questa schermata è molto simile a una normale [timeline](#timeline) e consente di
eseguire le stesse azioni su post (reazioni e menu opzioni a scomparsa), nonché aprire i profili
utente o il dettaglio di altri post della conversazione.

Se il dettaglio post viene aperto da una timeline (Home, Esplora, Preferiti, Segnalibri, contenuto
lista, lista post contenenti hashtag, dettaglio utente) sarà possibile navigare al post precedente o
al successivo con gesti di scorrimento orizzontale. Su schermi ampi (tablet e desktop), il dettaglio
post può essere affiancato all'elenco dei post in un layout a due pannelli.

<div style="text-align: center;">
  <img width="310" alt="post detail screen" src="../images/post_detail.png" />
</div>

## Dettaglio immagine

A partire da un video o un'immagine allegata è possibile aprire il visualizzatore a schermo intero.
Per le immagini, zoom (pinch-to-zoom) e trascinamento sono attivi di default, mentre il doppio tap
alterna tra ingrandimento e dimensione normale. Quando un post contiene più allegati, è possibile
scorrere orizzontalmente dall'uno all'altro.

Dal menu azioni della barra superiore, è possibile scaricare l'allegato sul tuo dispositivo,
condividerlo come file o come URL e, per le immagini, regolare le proporzioni nel caso in cui non
venissero visualizzate correttamente.

<div style="text-align: center;">
  <img width="310" alt="zoomable image detail screen" src="../images/image_detail.png" />
</div>

## Profilo utente

Lo scopo del profilo utente è visualizzare informazioni su un utente specifico e accedere
all'insieme dei contenuti che ha creato. Sono disponibili due versioni di questa schermata:
la _modalità classica_ (per account individuali) e la _modalità forum_ (per account di gruppo).

### Modalità classica { #modalita-classica }

Questa schermata si compone di due parti:

- un'intestazione che mostra nome visualizzato, nome utente, immagine profilo e immagine di
  copertina, il numero di seguaci/seguiti (da cui è possibile aprire la lista utenti), biografia
  e una serie di campi personalizzati;
- l'elenco dei post creati dall'utente, suddiviso nelle seguenti sezioni:
  - **Post** elenco dei post di primo livello creati dall'utente;
  - **Post e risposte** tutti i post comprese le risposte creati dall'utente;
  - **Media** ovvero post contenenti allegati multimediali;
  - **Fissati** ovvero i post fissati dall'utente sul proprio profilo;

Ciascun elemento di questi elenchi ti consente di accedere al
relativo [dettaglio post](#dettaglio-post).

Se hai effettuato l'accesso, l'intestazione mostrerà la tua relazione con questo utente:

- **Reciproci** (se vi seguite a vicenda);
- **Segui già** (se tu segui l'utente ma non segue te);
- **Ti segue** (se l'utente ti segue ma tu non lo segui);
- **Richiesta inviata** (se hai inviato una richiesta di seguirlo in attesa di approvazione);
- **Richiesta in attesa** (se hai ricevuto una richiesta di essere seguito in attesa di
  approvazione);
- nessuna relazione.

Se segui l'utente, vedrai anche lo stato delle notifiche (abilitate o disabilitate) sulla sua
attività.

Dal menu a scomparsa nella barra superiore è inoltre possibile:

- condividere l'URL del profilo utente;
- bloccare/sbloccare l'utente;
- silenziare (specificando per quanto tempo) e de-silenziare l'utente;
- cambiare la frequenza limite dei post di questo utente (gestibile successivamente in
  [gestione filtri](#gestione-filtri));
- gestire le [cerchie](#cerchie) a cui appartiene l'utente;
- segnalare l'utente agli amministratori;
- aggiungere una nota personale;
- aggiungere una [scorciatoia](#scorciatoie) all'istanza dell'utente (se diversa dalla tua);
- passare alla [modalità forum](#modalita-forum) (se si tratta di un gruppo).

Da questa schermata puoi anche iniziare a comporre un nuovo post menzionando direttamente l'utente.

<div style="text-align: center;">
  <img width="310" alt="user detail (classic mode) screen" src="../images/user_detail.png" />
</div>

### Modalità forum { #modalita-forum }

In modalità forum viene mostrata un'intestazione del gruppo (con immagine profilo, descrizione,
numero di seguaci e pulsante per seguire o smettere di seguire), seguita da tutti i post di primo
livello che sono stati ricondivisi dal gruppo, che possono essere interpretati come l'elenco degli
argomenti del forum. Si tratta di un tipo speciale di timeline da cui, facendo tap su ciascun
elemento, sarà possibile accedere al [dettaglio discussione](#dettaglio-discussione). Da questa
schermata puoi anche pubblicare direttamente un nuovo argomento nel gruppo.

Dal menu a scomparsa nella barra superiore è inoltre possibile abilitare o disabilitare le notifiche
per il gruppo, aggiungere una [scorciatoia](#scorciatoie) alla sua istanza oppure passare
alla [modalità classica](#modalita-classica).

<div style="text-align: center;">
  <img width="310" alt="user detail (forum mode) screen" src="../images/forum_list.png" />
</div>

## Dettaglio discussione

Questa schermata è molto simile a un [dettaglio post](#dettaglio-post) ma i commenti vengono
visualizzati con un layout in stile Lemmy, ovvero con un rientro a sinistra variabile in base al
loro livello di annidamento e con una barra colorata che rende più facile individuare le relazioni
di discendenza tra ogni post e le sue risposte.

<div style="text-align: center;">
  <img width="310" alt="thread detail screen" src="../images/thread_detail.png" />
</div>

## Elenco post contenenti un hashtag

L'elenco post contenenti un hashtag è un tipo speciale di [timeline](#timeline) che consiste
nell'aggregazione di tutti i post con all'interno determinato hashtag. Per il resto, questa
schermata ha la stessa struttura di una timeline.

Dalla barra superiore è possibile seguire (o smettere di seguire) l'hashtag in questione.

<div style="text-align: center;">
  <img width="310" alt="hashtag feed screen" src="../images/hashtag_feed.png" />
</div>

## Preferiti & segnalibri

I preferiti e i segnalibri sono tipi speciali di [timeline](#timeline) e hanno in tutto e per tutto
la stessa struttura delle timeline.

L'unica differenza è che, se un post viene rimosso dai preferiti o dai segnalibri rispettivamente,
esso scomparirà immediatamente dall'elenco.

<div style="text-align: center;">
  <img width="310" alt="favorites screen" src="../images/favorites.png" />
  <img width="310" alt="bookmarks screen" src="../images/bookmarks.png" />
</div>

## Hashtag seguiti

Questa schermata contiene l'elenco di tutti gli hashtag seguiti in ordine alfabetico e permette di
smettere di seguirli.

Ciascun elemento di questa lista permette di aprire
l'[elenco post](#elenco-post-contenenti-un-hashtag) associato.

<div style="text-align: center;">
  <img width="310" alt="followed hashtags screen" src="../images/followed_hashtags.png" />
</div>

## Esplora

A partire da questa sezione è possibile vedere i contenuti di tendenza nell'istanza a cui sei
connesso (oppure su un'istanza esterna scelta dal menu "⋮" della barra superiore tramite
**Seleziona istanza esterna**, con l'opzione per tornare all'istanza originale tramite **Torna
all'istanza originale**). La schermata è suddivisa nelle seguenti sezioni:

- **Hashtag** contiene l'elenco degli hashtag di tendenza, con il numero di persone che ne parlano
  e un grafico sul suo utilizzo nell'ultima settimana;<a href="#hashtag-usage-disclaimer">*</a>
- **Post** contenente l'elenco dei post di tendenza;
- **Link** visualizzazione aggregata degli URL utilizzati più frequentemente nei post;
- (solo per utenti registrati sulla propria istanza originale) **Per te** contiene l'elenco dei
  suggerimenti su chi seguire per il tuo utente.

L'apertura di un hashtag ti porterà all'[elenco dedicato](#elenco-post-contenenti-un-hashtag),
facendo tap su un post è possibile accedere al relativo [dettaglio](#dettaglio-post) e facendo tap
su un utente si aprirà il relativo [profilo](#profilo-utente). Infine, il tap su un
collegamento aprirà il browser esterno o una custom tab a seconda dell'opzione "Modalità apertura
URL" selezionata nelle [impostazioni](#impostazioni-applicazione).

<p id="hashtag-usage-disclaimer">
* il numero di giorni per cui sono disponibili le statistiche di utilizzo può variare da 1 a 7 a
seconda della tipologia di istanza
</p>

<div style="text-align: center;">
  <img width="310" alt="explore screen (hashtags section)" src="../images/explore_hashtags.png" />
  <img width="310" alt="explore screen (links section)" src="../images/explore_links.png" />
</div>

## Ricerca

Questa schermata permette di effettuare ricerche nel Fediverso: contiene un campo di ricerca per
inserire il testo da usare come criterio e un selettore a schede per selezionare il tipo di
risultato desiderato (**Post**, **Utenti**, **Hashtag** o **Gruppi**).

**Attenzione**: non è possibile effettuare la ricerca a meno che non sia stato inserito un
criterio non vuoto.

Facendo tap su un hashtag sarà possibile accedere al
relativo [elenco post](#elenco-post-contenenti-un-hashtag),
facendo tap su un post si aprirà il relativo [dettaglio](#dettaglio-post) e facendo tap su un utente
o su un gruppo si aprirà il [profilo](#profilo-utente) associato.

<div style="text-align: center;">
  <img width="310" alt="search screen (posts section with 'raccoon' keyword)" src="../images/search.png" />
</div>

## Notifiche

Questa schermata contiene l'elenco delle notifiche per gli eventi a cui sei iscritto, ed è
disponibile unicamente per gli utenti registrati.

Il contenuto principale presenta l'elenco delle notifiche, ciascuna delle quali appartiene a una
delle seguenti categorie:

- **Post** un utente per cui hai abilitato le notifiche ha pubblicato un nuovo post;
- **Modifica** un post che hai ricondiviso è stato modificato dal suo autore;
- **Menzione** sei stato menzionato in un post;
- **Ricondivisione** uno dei tuoi post è stato ricondiviso;
- **Preferito** uno dei tuoi post è stato aggiunto ai preferiti;
- **Seguace** qualcuno ha iniziato a seguirti;
- **Richiesta di essere seguito** qualcuno ti ha inviato una richiesta di essere seguito;
- **Sondaggio** un sondaggio a cui hai partecipato è scaduto;
- **Citazione** qualcuno ha citato un tuo post (è possibile anche revocare la citazione
  direttamente dalla notifica);
- **Aggiornamento citazione** un post che hai citato è stato modificato dal suo autore.

Dal menù della barra superiore è possibile selezionare/deselezionare specifiche categorie di
notifiche e filtrare i risultati visualizzati nell'elenco.

Inoltre, in questa schermata è possibile:

- contrassegnare tutte le notifiche come lette, semplicemente aggiornando la pagina (che azzererà il
  contatore delle non lette);
- eliminare tutte le notifiche utilizzando il pulsante "Checkmark" nella barra in alto.

**Attenzione**: dopo essere state eliminate, le notifiche verranno cancellate dal server e non sarà
più possibile visualizzarne l'elenco!

Facendo tap su ciascuna voce della lista è possibile aprire il
relativo [profilo utente](#profilo-utente) o [dettaglio post](#dettaglio-post).

<div style="text-align: center;">
  <img width="310" alt="inbox screen" src="../images/inbox.png" />
</div>

## Profilo

Se l'app è in esecuzione in modalità anonima, la schermata Profilo contiene il pulsante Accedi per
avviare il flusso di autenticazione. Se invece hai già effettuato l'accesso, verrà utilizzata una
schermata simile a un normale [profilo utente](#profilo-utente), con alcune opzioni
specifiche per azioni sul tuo account.

Se disponi di più account, nella barra superiore apparirà un pulsante "Gestisci account" per
effettuare il passaggio da uno all'altro tramite una bottom sheet.

### Login

Il metodo più comune per accedere alle piattaforme federate come Friendica o Mastodon è OAuth2,
ovvero un flusso basato sul browser grazie al quale all'app viene concesso un token temporaneo con
cui eseguire una serie di operazioni specifiche per conto dell'utente (ad esempio creare post,
seguire un utente, ottenere l'elenco dei post da chi si segue, ecc.).

Questo metodo è preferibile in quanto:

- il tuo nome utente/password non lasciano mai il browser e rimangono sconosciuti a tutti i
  soggetti terzi (inclusa l'app Raccoon);
- il livello di accesso è più granulare, il che significa che è possibile controllare i vari ambiti
  (chiamati _scope_) per cui ogni singolo token può essere utilizzato;
- i token possono essere revocati in qualsiasi momento, facilitando la mitigazione degli accessi
  potenzialmente indesiderati.

I server Friendica, d'altro canto, consentono agli utenti di autenticare le chiamate utilizzando
lo standard HTTP Basic, che richiede l'immissione delle credenziali (nome utente e password)
nell'app di terze parti che intende utilizzarle.

Il flusso di accesso prevede due tra questi passaggi:

- una schermata introduttiva dove si sceglie la piattaforma e la modalità di login (la doppia scelta
  OAuth2/HTTP Basic è disponibile solo su Friendica);
- la selezione dell'istanza (solo per OAuth2) dove specificare il server a cui connettersi — per
  Friendica è possbile scegliere da un menù a tendina o inserire manualmente il nome di dominio se
  non presente, per tutte le altre piattaforme dovrai inserire manualmente il dominio del server (ad
  es. `mastodon.social`);
- inserire il dominio dell'istanza e le credenziali (solo per HTTP Basic), dove dovrai selezionare
  la tua istanza Friendica (da un elenco a tendina o inserendolo manualmente se non presente) e
  immettere le tue credenziali.

Se non disponi di un account, puoi usare il collegamento **Registrati ora!** nella schermata di
login per aprire la pagina di registrazione dell'istanza nel browser, quindi effettuare il login
nell'app.

<div style="text-align: center;">
  <img width="310" alt="login intro screen" src="../images/login_1.png" />
  <img width="310" alt="select instance screen" src="../images/login_2.png" />
  <img width="310" alt="select instance screen" src="../images/login_3.png" />
</div>

### Il tuo profilo

Come affermato in precedenza, questa schermata è molto simile a un
normale [profilo utente](#profilo-utente). Nell'intestazione, al posto del pulsante per seguire o
attivare le notifiche sarà presente un pulsante "Modifica profilo"
che permette di accedere alle [preferenze del profilo](#impostazioni-account).

<div style="text-align: center;">
  <img width="310" alt="profile screen" src="../images/profile.png" />
</div>

## Elenco utenti

Questa schermata contiene un elenco generico di utenti; può essere aperto sia
dal [dettaglio post](#dettaglio-post) (per visualizzare chi ha aggiunto un post ai preferiti o lo ha
ricondiviso) o dal [profilo utente](#profilo-utente) (per visualizzare chi sta seguendo o è seguito
da un determinato utente). Per ogni utente vengono mostrati l'immagine profilo, il nome visualizzato
e il nome utente, oltre al corrispondente stato di relazione con il tuo account.

Puoi utilizzare i pulsanti Segui/Invia richiesta/Reciproci per modificare la tua relazione con
questo utente. Quando consulti il tuo elenco di seguaci o seguiti, dal menu "⋮" della barra
superiore puoi anche esportare la lista.

<div style="text-align: center;">
  <img width="310" alt="user list screen (profile following)" src="../images/user_list.png" />
</div>

## Richieste di essere seguito

Se nelle tue [impostazioni del profilo](#impostazioni-account) hai abilitato l'approvazione manuale
per le richieste di essere seguito, questa schermata contiene l'elenco delle richieste da te
ricevute che risultano in attesa di approvazione.

Per ciascuna delle voci dell'elenco è possibile accettare o rifiutare la richiesta nonché
visualizzare il [profilo](#profilo-utente) dell'utente.

<div style="text-align: center;">
  <img width="310" alt="follow request screen" src="../images/follow_requests.png" />
</div>

## Informazioni istanza

Questa schermata contiene una serie di informazioni relative all'istanza cui si connesso, in
particolare:

- immagine di copertina;
- nome di dominio;
- descrizione;
- contatto utente principale;
- lista di regole che devono essere rispettate dai membri dell'istanza;
- tipologia di backend e versione del software in esecuzione sul server.

<div style="text-align: center;">
  <img width="310" alt="node info screen" src="../images/node_info.png" />
</div>

## Informazioni sull'applicazione

Questa finestra di dialogo contiene alcune informazioni aggiuntive a proposito dell'app:

- nome e codice di versione;
- un pulsante per aprire un form di inserimento commenti;
- il link alla pagina principale dell'app su GitHub;
- il link al blog del progetto;
- una scorciatoia di accesso al gruppo Friendica dedicato all'app;
- un link alla room Matrix dedicata al progetto;
- un link a questo manuale utente.

Inoltre, questa finestra di dialogo contiene il punto di accesso a due schermate informative:

- una pagina di Riconoscimenti che elenca tutti coloro i quali hanno contribuito all'app;
- la lista delle licenze relative alle librerie e alle risorse usate nell'app.

<div style="text-align: center;">
  <img width="310" alt="app information dialog" src="../images/app_info.png" />
  <img width="310" alt="licenses screen" src="../images/licenses.png" />
</div>

## Impostazioni account

Questa schermata ti consente di modificare i dati del tuo profilo e configurare (in una certa
misura) la rilevabilità e visibilità del tuo profilo.

Dal menu "⋮" nella barra superiore puoi inoltre inserire un'emoji personalizzata nel nome
visualizzato o nella biografia, oppure aprire la pagina web esterna per eliminare il tuo account.

I dati e le preferenze del profilo che possono essere modificati sono:

- nome visualizzato;
- biografia;
- immagine profilo; <a href="#user-profile-experimental-disclaimer">*</a>
- immagine copertina; <a href="#user-profile-experimental-disclaimer">*</a>
- campi personalizzati; <a href="#user-profile-experimental-disclaimer">*</a>
- bot (per contrassegnare l'account come bot);
- abilita approvazione manuale delle richieste di essere seguito (`locked`);
- rendi l'account visibile nelle ricerche (`discoverable`);
- rendi private le liste dei seguaci e seguiti (`hide_collections`);
- escludi i tuoi post dalle timeline pubbliche (`no_index`);
- **Politica di citazione** predefinita (`Tutti`, `Seguaci` o `Nessuno`, su Mastodon e backend
  compatibili).

<p id="user-profile-experimental-disclaimer">
* a seconda del backend questi campi potrebbero non essere modificabili, ad es. ci sono dei
problemi di compatibilità noti in alcune versioni di Friendica
</p>

<div style="text-align: center;">
  <img width="310" alt="edit profile screen" src="../images/edit_profile.png" />
</div>

## Impostazioni applicazione

Questa schermata consente di personalizzare l'aspetto e il comportamento dell'applicazione. È
costituita dalle seguenti sezioni:

- **Generali**
  - **Lingua** configura la lingua dell'interfaccia utente;
  - **Tipo di feed predefinito** configura il tipo di elenco predefinito della schermata Timeline;
  - **Configura tipi feed** consente di aggiungere, rimuovere e riordinare i tipi di feed
    disponibili nella schermata Timeline (feed predefiniti, cerchie, canali e gruppi);
  - **Visibilità predefinita post** configura la visibilità predefinita (Pubblica, Non in lista,
    Solo seguaci o Solo menzioni; più le opzioni solo-locale su istanze compatibili) usata per i
    nuovi post;
  - **Visibilità predefinita risposte** configura la visibilità predefinita delle risposte;
  - **Modalità apertura URL** configura la modalità di apertura degli URL (sul browser di sistema
    oppure tramite "custom tab");
  - **Escludi risposte dalla timeline** determina se le risposte vengono incluse o meno nella
    Timeline principale;
  - **Apri i gruppi in modalità forum di default** determina se gli account di gruppo vengono aperti
    di default in modalità forum (invece che in modalità classica);
  - **Modalità caricamento immagini** permette di configurare la politica da usare per il
    caricamento delle immagini, scegliendo uno tra questi valori:
    - **Sempre** le immagini vengono caricate automaticamente indipendentemente dalla connessione di
      rete;
    - **Su richiesta** le immagini non vengono mai caricate a meno che non si utilizzi il pulsante
      "Carica" per avviare manualmente il caricamento;
    - **In WiFi** le immagini vengono caricate automaticamente se sei connesso in WiFi, su richiesta
      se stai utilizzando una connessione dati (modalità risparmio dati mobili);
  - **Markup per la composizione** determina la sintassi di formattazione per i nuovi post (Testo
    semplice — ovvero senza formattazione — BBCode — specifico di Friendica — HTML o Markdown —
    specifico di Mastodon);<a href="#markdown-formatting">*</a>
  - **Numero massimo righe testo post** configura il numero massimo di righe che verrà visualizzato
    nelle timeline per ciascun post;
  - **Profondità risposte in conversazione** configura quanti livelli di annidamento delle risposte
    vengono caricati e mostrati nelle conversazioni;
  - **Servizio di traduzione** permette di configurare e selezionare un server **LibreTranslate**
    personalizzato (URL del server e chiave API opzionale) per la traduzione dei post;
  - **Modalità notifiche** permette di configurare la strategia da usare per le notifiche scegliendo
    tra i seguenti valori:
    - **Push** ricevi le notifiche push cifrate end-to-end attraverso
      UnifiedPush;<a href="#notifications-unifiedpush">**</a>
    - **Pull** controlla periodicamente in background la presenza di nuove
      notifiche;<a href="#notifications-background-check">***</a>
    - **Disabilitate** le notifiche saranno ricevute all'avvio dell'app o facendo refresh della
      lista manualmente;
  - **Stato notifiche push** visualizza lo stato dell'integrazione UnifiedPush e del permesso per le
    notifiche (es. "Attivo" o "Inizializzazione…"; se sul dispositivo sono disponibili più
    distributori, la voce "Seleziona distributore" permette di aprire una bottom sheet per
    sceglierne uno);
  - **Controlla notifiche in background** (se la strategia selezionata è "Pull") configura
    l'intervallo di tempo tra le verifiche periodiche delle notifiche in arrivo;
- **Aspetto**
  - **Layout post** configura l'aspetto dei post nelle timeline (Completo, Compatto, Senza
    distrazioni, Scheda);
  - **Tema UI** configura il tema di colori (predefinito di sistema, chiaro, scuro o scuro
    ottimizzato per display AMOLED);
  - **Tipo di carattere** configura il tipo di carattere usato nell'interfaccia utente;
  - **Dimensione testo** configura il fattore di scala che sarà applicato ai font nell'interfaccia
    utente;
  - **Colore tema** permette di selezionare un colore a partire dal quale verrà generata una palette
    di colori Material 3;
  - **Tema barra delle risposte** configura la palette di colori usata per le barre verticali delle
    risposte annidate nelle discussioni;
  - **Material You** (Android) genera una palette di colori a partire dall'immagine di sfondo;
  - **Nascondi barra di navigazione durante lo scroll** determina se la barra di navigazione
    inferiore (e la barra superiore) vengono nascoste durante lo scorrimento del contenuto interno;
  - **Icona applicazione** (Android) permette di selezionare un'icona per l'applicazione
    (predefinita o "classica");
  - **Tema barra di stato e di navigazione** (Android) permette di cambiare il tema della barra di
    stato superiore e della barra di navigazione di sistema inferiore;
- **NSFW**
  - **Gestione filtri** apre la schermata di [gestione](#gestione-filtri) degli utenti bloccati e
    silenziati;
  - **Includi contenuti NSFW** abilita un filtro lato client sui contenuti contrassegnati come
    sensibili;
  - **Offusca media NSFW** permette, se i contenuti sensibili sono inclusi, di offuscare le immagini
    e nascondere i video all'interno delle timeline;
- **Debug**
  - **Informazioni sull'app** apre la finestra di dialogo delle
    [informazioni sull'applicazione](#informazioni-sullapplicazione);
  - **Abilita segnalazioni anonime arresti anomali** determina se abilitare o meno le segnalazioni
    anonime inviate in caso di arresto anomalo per tutti gli account (affinché la modifica sia
    effettiva sarà necessario riavviare l'applicazione);
- **Altro**
  - **Esporta impostazioni** salva le impostazioni attuali in un file JSON (per poterle importare
    nuovamente se cambi account o cancelli i dati dell'applicazione);
  - **Importa impostazioni** carica le impostazioni dell'app da un file JSON.

<p id="markdown-formatting">
* scegliere con cautela: <em>Markdown</em> è supportato solo da alcune versioni di Mastodon (es.
glitch-soc), se non sei sicuro/a di quel che stai facendo usa HTML o testo semplice, altrimenti i
tuoi post potrebbero non essere formattati correttamente!
</p>

<p id="notifications-unifiedpush">
** affinché UnifiedPush funzioni, sul tuo dispositivo deve essere installato un distributore, ad es.
<a href="https://unifiedpush.org/users/distributors/nextpush/">NextPush</a> che deve essere abbinato
all'app NextPush ospitata in Cloud dove hai effettuato l'accesso e configurato l'account remoto che
stai utilizzando sulla tua istanza
</p>

<p id="notifications-background-check">
*** per funzionare, è necessario che all'app non sia applicata alcuna restrizione per l'attività in
background, controlla le impostazioni di risparmio energetico di Raccoon nelle impostazioni di sistema
</p>

<div style="text-align: center;">
  <img width="310" alt="settings screen, part 1" src="../images/settings_1.png" />
  <img width="310" alt="settings screen, part 2" src="../images/settings_2.png" />
</div>

## Gestione filtri

Questa schermata consente di gestire e revocare le restrizioni attualmente applicate ad altri
account o parole chiave. È suddivisa in quattro sezioni:

- **Silenziati** dedicata agli utenti che sono stati silenziati;
- **Bloccati** dedicata agli utenti bloccati;
- **Limitati** dedicata agli utenti con una quota di pubblicazione;
- **Parole** per filtri specifici basati su parole da escludere dalle timeline (puoi aggiungere nuove
  parole dal menu "⋮" nella barra superiore).

<div style="text-align: center;">
  <img width="310" alt="manage bans screen" src="../images/manage_bans.png" />
</div>

## Creazione post

Questa schermata consente di creare nuovi post, risposte, citazioni o modifiche. Il menu azioni
nella barra superiore contiene le seguenti voci (in base alla modalità corrente e alle funzionalità
supportate dall'istanza):

- **Salva bozza** cambia il tipo di pubblicazione da immediata o schedulata a bozza;
- **Imposta schedulazione** / **Modifica data schedulazione** imposta o aggiorna la data e l'orario
  di pubblicazione schedulata;
- **Pubblica immediatamente** riporta il post dalla modalità bozza o schedulata alla pubblicazione
  immediata;
- **Inserisci emoji** permette di inserire una emoji personalizzata;
- **Visualizza anteprima** apre un'anteprima del post (solo se la modalità di markup attiva _non_ è
  "Testo semplice");
- **Aggiungi spoiler**/**Rimuovi spoiler** per aggiungere o rimuovere lo spoiler del post;
- **Aggiungi titolo**/**Rimuovi titolo** per aggiungere o rimuovere il titolo del post (solo su
  Friendica);
- **Aggiungi sondaggio**/**Rimuovi sondaggio** per allegare o rimuovere un sondaggio con opzioni
  personalizzate, scelta multipla e data di scadenza (su Mastodon e derivati, quando non sono
  presenti allegati o un post citato);
- **Inserisci lista** aggiunge un elenco puntato (solo in modalità di testo formattato);
- **Cambia tipo markup** permette di cambiare la sintassi di markup utilizzata per il testo
  formattato nel post corrente;
- **Politica di citazione** sovrascrive chi può citare questo post (`Tutti`, `Seguaci` o `Nessuno`,
  sui backend compatibili quando non si salva come bozza).

Sotto alla barra è presente un'intestazione che visualizza:

- l'indicazione dell'utente corrente (che sarà l'autore del post);
- la visibilità del post (Pubblica, Non in lista, Solo seguaci, Solo menzioni, visibilità
  solo-locale su istanze compatibili oppure una cerchia Friendica);
- la data e l'orario di schedulazione (per i post schedulati);
- il numero di caratteri attuale/numero di caratteri massimo consentito in base alle impostazioni
  dell'istanza.

Al di sotto dell'intestazione sono presenti il campo di testo principale per il corpo del post (con
suggerimenti di completamento automatico digitando menzioni `@` o hashtag `#`), un interruttore per
contrassegnare il contenuto come sensibile (**NSFW**) e gli eventuali allegati multimediali (con
testo alternativo modificabile), l'editor del sondaggio o l'anteprima del post citato. Prima della
pubblicazione, Raccoon può anche avvisarti se manca il testo alternativo su un allegato o se una
risposta ha visibilità più ampia rispetto al post a cui risponde.

Nella parte inferiore della schermata è presente una barra degli strumenti con:

- **Aggiungi immagine** per aggiungere un'immagine dal dispositivo come allegato (disabilitato
  quando è presente un sondaggio o una citazione non compatibile con allegati);
- **Inserisci immagine nel testo** per aggiungere un'immagine dal dispositivo all'interno del testo
  del post (solo su Friendica);
- pulsanti di formattazione (mostrati solo se la modalità di markup _non_ è "Testo semplice"):
  - **Aggiungi link** per aggiungere un collegamento ipertestuale;
  - **Grassetto** per inserire del testo in grassetto;
  - **Corsivo** per inserire del testo in corsivo;
  - **Sottolineato** per inserire del testo sottolineato;
  - **Barrato** per inserire del testo sbarrato;
  - **Larghezza fissa** per inserire del testo con carattere a larghezza fissa;
- **Procedi** pulsante per procedere all'invio del post che può presentare:
  - un'icona Invia per la pubblicazione immediata;
  - un'icona Salva per il salvataggio in bozze;
  - un'icona Orologio per i post schedulati.

<div style="text-align: center;">
  <img width="310" alt="composer screen" src="../images/composer.png" />
</div>

## Creazione segnalazione

Questa schermata consente di creare una segnalazione per un utente o per uno specifico post.

In alto è presente un selettore per selezionare la categoria di violazione tra:

- **Spam** il post è spam o l'utente sta inviando spam;
- **Problema legale** il post o l'utente violano alcune normative esistenti;
- **Violazione regole del server** (solo Mastodon) il post o l'utente non sta rispettando le regole
  dell'istanza (in questo caso dovrai selezionare quale regola in particolare è stata
  violata);<a href="#report-rule-disclaimer">*</a>
- **Altro** qualsiasi altro tipo di problema.

Sotto al selettore categoria, è presente un campo di testo per inserire il contenuto della
segnalazione e, infine, viene mostrato uno switch "Inoltra segnalazione" al fine di selezionare se
questo rapporto deve essere consegnato solo agli amministratori dell'istanza locale o, se stai
segnalando un contenuto proveniente da un'istanza federata, la segnalazione deve essere inoltrata
anche agli amministratori dell'istanza di origine.<a href="#report-forward-disclaimer">**</a>

<p id="report-rule-disclaimer">
* su Friendica le violazioni delle regole non sono supportate e, se questa opzione è inviata, la
richiesta viene rifiutata (con un errore 422 - unprocessable entity); pertanto questa categoria di
segnalazioni è stata nascosta
</p>
<p id="report-forward-disclaimer">
** su Friendica questo interruttore è supportato (non determina un errore 422) ma di fatto non
sembra avere alcun effetto
</p>

<div style="text-align: center;">
  <img width="310" alt="create report screen" src="../images/report.png" />
</div>

## Lascia un commento

Questo modulo consente di inviare un commento agli sviluppatori per segnalare un malfunzionamento o
suggerire delle migliorie.

Oltre al testo del commento, è possibile specificare un indirizzo email opzionale (ad esempio se
desideri essere contattato per chiarimenti).

Questo modulo è solo una schermata di utilità per coloro che preferiscono non utilizzare l'issue
tracker su GitHub (ad es. perché non hanno un account).

Attenzione: questa funzionalità può essere utilizzata solo se l'opzione "Abilita segnalazioni
anonime arresti anomali" è abilitata nella schermata [impostazioni](#impostazioni-applicazione).

<div style="text-align: center;">
  <img width="310" alt="submit user feedback screen" src="../images/user_feedback.png" />
</div>

## Cerchie

Questa schermata contiene tutti i feed personalizzati che possono essere utilizzati nella timeline,
ovvero:

- gli elenchi definiti dall'utente (come liste Mastodon
  o [cerchie](https://wiki.friendi.ca/docs/groups-and-privacy) Friendica);
- i [canali](https://wiki.friendi.ca/docs/channel) Friendica;
- un elemento per ogni gruppo tra i contatti che segui.

> Il motivo per cui tutti questi elementi eterogenei si trovano nella stessa lista è perché vengono
> tutti restituiti dalla stessa API, per compatibilità con i client Mastodon.

Al fine di rendere la consultazione più facile, Raccoon suddivide in sezioni la lista, con
un'intestazione di sezione che specifica il tipo dei contenuti sottostanti.

Tra queste tre categorie, l'unica che consente di essere modificata è la prima, per la quale è
possibile utilizzare il pulsante "⋮" per:

- modificare il nome;
- eliminare la cerchia;
- visualizzare i contatti che ne fanno parte e aggiungerne di nuovi (con il pulsante "+") o
  rimuovere quelli esistenti.

Va tenuto presente che in Friendica, come impostazione predefinita, tutti i contatti che non sono di
tipo gruppo vengono aggiunti alla cerchia "Amici" mentre tutti i contatti di tipo gruppo vengono
aggiunti alla cerchia "Gruppi". Pur essendo create in automatico dal sistema, "Amici" e "Gruppi"
sono cerchie normalissime che possono essere modificate o eliminate.

Facendo tap su ogni voce della lista cerchie, verrà aperta la lista dei post corrispondenti, ovvero:

- la [modalità forum](#modalita-forum) per i gruppi;
- una timeline dedicata per tutte le altre cerchie.

<div style="text-align: center;">
  <img width="310" alt="circle list screen" src="../images/circles_list.png" />
  <img width="310" alt="circle detail screen" src="../images/circle_detail.png" />
</div>

## Messaggi diretti (solo Friendica)

Questa sezione contiene l'elenco delle conversazioni private con i tuoi contatti. Per ciascuna
voce nell'elenco, vengono visualizzati:

- immagine profilo del contatto, nome utente e nome visualizzato;
- titolo della conversazione (per impostazione predefinita il primo messaggio);
- le prime righe dell'ultimo messaggio;
- numero totale di messaggi;
- tempo trascorso dalla ricezione dell'ultimo messaggio.

Facendo tap su ciascuna voce è possibile aprire il dettaglio conversazione, che ha l'aspetto di una
chat tradizionale a "fumetti" con un campo di testo nella parte inferiore dello schermo per inviare
nuovi messaggi.

Da notare che i messaggi vengono scaricati man mano che arrivano finché questa schermata è aperta,
altrimenti sarà necessario fare refresh manualmente sull'elenco delle conversazioni.

<div style="text-align: center;">
  <img width="310" alt="conversation list screen" src="../images/dm_list.png" />
  <img width="310" alt="conversation  detail screen" src="../images/dm_detail.png" />
</div>

## Galleria (solo Friendica)

Questa schermata contiene l'elenco degli album presenti nella tua galleria multimediale. Per ogni
album è possibile modificare il nome, eliminarlo oppure, facendo tap sulla corrispondente voce
dell'elenco, accedere alle immagini in esso contenute.

Per ogni immagine all'interno di un album è possibile:

- modificare la descrizione;
- eliminarla dalla galleria;
- spostarla in un altro album.

<div style="text-align: center;">
  <img width="310" alt="gallery list screen" src="../images/gallery_list.png" />
  <img width="310" alt="gallery  detail screen" src="../images/gallery_detail.png" />
</div>

## Elementi da pubblicare

Questa schermata contiene tutte le voci in attesa di pubblicazione ed è suddivisa in due sezioni:

- **Schedulati** ovvero l'elenco dei post per cui è impostata una schedulazione;
- **Bozze** ovvero l'elenco delle bozze da te create;

ogni elemento può essere eliminato oppure, facendo tap sulla corrispondente voce dell'elenco, aperto
in modalità modifica.

**Attenzione**: nella maggior parte dei casi i post programmati <u>non</u> possono essere modificati
tranne che per la data di pianificazione, quindi il modo consigliato di salvare un post e
modificarlo per in un secondo momento è:

- creare un post con visibilità "Solo menzioni" (`direct`) senza menzionare alcun utente in modo
  che sia visibile solo a te;
- creare una bozza, tenendo presente che le bozze sono solo **record locali** salvati
  nel database dell'applicazione e non vengono archiviati da nessuna parte in remoto, quindi li
  perderai se cambi dispositivo o cancelli i dati di Raccoon.

<div style="text-align: center;">
  <img width="310" alt="unpublished items screen" src="../images/drafts.png" />
</div>

## Calendario (solo Friendica)

In questa schermata viene visualizzato il calendario degli eventi, ovvero l'elenco di tutti eventi
condivisi con te suddivisi per mese con, per ciascuna voce:

- titolo dell'evento;
- data di inizio;
- (opzionale) data di fine;
- (opzionale) posizione.

È possibile esportare ogni evento nel calendario del tuo dispositivo e, facendo tap
sugli elementi della lista, accedere alla schermata di dettaglio in cui verranno visualizzati
maggiori dettagli (ad es. una descrizione più estesa).

<div style="text-align: center;">
  <img width="310" alt="calendar event list screen" src="../images/calendar_list.png" />
  <img width="310" alt="event detail screen" src="../images/calendar_detail.png" />
</div>

## Annunci (solo Mastodon)

Questa schermata permette di visualizzare la lista degli annunci pubblicati dagli amministratori
dell'istanza.

Per ogni elemento di questa lista, viene visualizzato:

- un indicatore "non letto" (se il messaggio è nuovo);
- il contenuto testuale dell'annuncio;
- la lista delle reazioni degli utenti;
- la data di pubblicazione.

Ogni volta che viene fatto un refresh della pagina, gli elementi non letti verranno contrassegnati
come letti.

Puoi fare tap su una delle reazioni esistenti per incrementare il contatore di 1, oppure puoi
utilizzare il pulsante "+" per aggiungere una nuova reazione (quando le reazioni sono abilitate per
l'annuncio). Se fai una seconda volta tap sulla tua reazione, questa verrà rimossa e di conseguenza
il contatore verrà decrementato di 1.

<div style="text-align: center;">
  <img width="310" alt="announcements screen" src="../images/announcements.png" />
</div>

## Scorciatoie

Questa schermata presenta una lista delle scorciatoie verso istanze esterne che sono state aggiunte
dal menu a tendina dei post o dei profili utente. Utilizzando il pulsante "⋮" è possibile rimuovere
gli elementi dalla lista.

Facendo tap su ognuno di essi, verrà invece visualizzata la timeline dell'istanza corrispondente. La
schermata è in tutto e per tutto simile a una normale [timeline](#timeline) ma, ogni qualvolta
si effettua un'interazione (ad es. aggiungere ai preferiti o ai segnalibri), il post viene
"convertito" nel riferimento corrispondente sull'istanza attuale e l'azione ha effetto su
quest'ultimo (ragion per cui le operazioni potrebbero richiedere un po' più di tempo).

<div style="text-align: center;">
  <img width="310" alt="shortcut list screen" src="../images/shortcut_list.png" />
  <img width="310" alt="shortcut timeline screen" src="../images/shortcut_detail.png" />
</div>
