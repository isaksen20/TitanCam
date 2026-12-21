# TitanCam

TitanCam er en Android-kameraapp for **Unihertz Titan 2 Elite (standardmodellen)**, basert på Open Camera 1.57 av Mark Harman. Appen har pakkenavnet `no.titancam.camera` og kan installeres ved siden av de andre kameraappene. Bilder lagres som standard i `DCIM/TitanCam`.

## Testversjon 0.2.0

- Fullskjermsøker er standard. Knappen med utsnittsikonet bytter mellom **Fullskjerm** og **Hele utsnittet**. Valget lagres separat for foto og video. Fullskjerm beskjærer kun forhåndsvisningen og skjuler navigasjonsfeltet. Et sveip fra kanten viser systemnavigasjonen igjen.
- Zoomlinjen har **1×**, **2×**, **10×** og en skyver mellom 2× og høyeste tilgjengelige zoom opp til 10×. På fastvaren vi testet, bruker TitanCam hovedkameraet og viser **Digital** ved zoom. Når Android tilbyr et logisk kamera, kan kameradriveren bytte objektiv når appen ber om zoomforholdet.
- Den egne blitsknappen veksler mellom av, auto og på i fotomodus. I videomodus kan den slå kontinuerlig lys av og på. Bare innstillinger som støttes av det aktive kameraet, er tilgjengelige.
- TitanCam bruker **FUNC1** som utløser når Unihertz sender tastehendelsen til den åpne appen. På testtelefonen ble fire nye FUNC1-trykk registrert i Androids inndatalogg uten at TitanCam mottok tastehendelsen. Unihertz-snarveien kan brukes til å åpne appen. Standard kameratast, volumtast og eventuell mellomromstast støttes som utløser i den åpne appen.

## Tidligere testversjoner

- På Titan 2 Elite velges Camera2 ved førstegangsoppsett når de synlige kameraene oppfyller Open Cameras støttekrav. Fra 0.1.1 gjenkjennes Elite også via fastvarenavnet. Oppgraderer du fra 0.1.0, kan du bytte API under **Innstillinger → Kamera-API**. Kameramodus og bildeformat bruker Open Cameras eksisterende forhåndsvisning med riktig sideforhold. Zoomskyveren, klokken, batteri- og lagringsindikatorene skjules som standard for å gi mer plass. Knipezoom er tilgjengelig.
- Mellomromstasten tar et bilde eller starter og stopper video. Den kan slås av under **Flere kamerakontrollere**. Den røde sideknappen kan konfigureres til å åpne **TitanCam** som app i telefonens snarveiinnstillinger. [Unihertz om sideknappen og skjermen](https://www.unihertz.com/products/titan-2-elite)
- **Frys bevegelse (eksperimentell)** ligger under **Fotoinnstillinger**. Bruk vanlig fotomodus med automatisk ISO og blits av. Med en fersk lysmåling prøver appen 1/250 s hvis kameraet ellers ville brukt lengre tid. På kameraer som rapporterer støtte ber TitanCam Camera2 prioritere lukkertiden. På kameraer med manuell sensorkontroll kan appen i stedet beregne ISO fra lysmålingen før bildet og begrense forkortelsen når ISO når sensortaket. Mer støy eller mørkere bilder er mulig. Valget er av som standard. [Androids dokumentasjon for eksponeringsprioritet](https://developer.android.com/reference/android/hardware/camera2/CaptureRequest.html#CONTROL_AE_PRIORITY_MODE)
- **Innstillinger → Om TitanCam → Kopier til utklippstavlen** viser fastvare, offentlige Camera2-ID-er, brennvidder, fokusmoduser og støttede eksponeringskontroller. Ta et bilde før du åpner menyen for å få med lukkertid, ISO, autofokusstatus og eventuell aktiv fysisk ID fra siste bilde i den åpne kamerasesjonen. Verdier som vises som `null` ble ikke rapportert av kameraet.

## Funn for Titan 2 Elite

| Spørsmål | Funn og konsekvens for TitanCam |
| --- | --- |
| Kan en vanlig APK bruke fysisk 2×? | Unihertz oppgir hovedkamera og tele. GCam-utvikleren fant at tele og det logiske flerkameraet var systemreservert på fastvaren de testet. 2×-knappen i den porten beskjærer hovedkameraet. Bruk Unihertz-kameraet for optisk tele inntil en offentlig Camera2-ID eller et tilgjengelig logisk kamera er bekreftet på Android 17. Ingen optisk 2×-etikett bør vises uten slik bekreftelse. [Unihertz](https://www.unihertz.com/products/titan-2-elite) · [GCam-portens test](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) · [AOSP om systemkameraer](https://source.android.com/docs/core/camera/system-cameras) |
| Hvorfor svikter fokus? | Porten rapporterer to programfeil ved trykkfokus, en manglende AF-utløsning med fokussporing og forskjøvede trykkkoordinater. Open Camera beregner fokusområdet fra visningen og utløser AF der kameraet støtter det. Verifiser på telefonen med et nært og et fjernt motiv i samme utsnitt. Hvis det optiske telekameraet er mykt også i Unihertz-appen, sammenlign flere avstander og skjermposisjoner i godt lys for å identifisere nærgrense, reproduserbar fokusjakt eller ujevn skarphet. [GCam-porten](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) · [Open Camera-hjelpen](https://opencamera.sourceforge.io/help.html) |
| Hvorfor blir et raskt tatt bilde uskarpt? | Tiden fra knappetrykk til eksponering, eksponeringens lengde og ventetiden før neste bilde er tre forskjellige målinger. Kortere eksponering fryser motivbevegelse. Optisk stabilisering demper håndbevegelse. Googles HDR+ bruker flere bilder for bedre signal og dynamikk, mens vanlig HDR-bracketing kan gi dobbelkonturer på bevegelige motiver. Test enkeltbilder med 1/125–1/250 s som praktisk startpunkt i innelys og 1/500 s for raskere motiv i godt lys. [Google Research om HDR+](https://research.google/pubs/burst-photography-for-high-dynamic-range-and-low-light-imaging-on-mobile-cameras/) · [Google om HDR med bracketing](https://research.google/blog/hdr-with-bracketing-on-pixel-phones/) |
| Hvordan bør søkeren bruke skjermen? | Skjermen er 4,03 tommer og 1080 × 1200. En stående 3:4-søker bruker 900 × 1200 av panelet før systeminnrykk, med 90 piksler på hver side ved sentrering. Bruk forhåndsvisning som viser hele bildeutsnittet, zoom med klypebevegelse og få kontroller over motivet. En eventuell skjermfyllende 16:9-videosøker bør markere nøyaktig opptaksramme og bruke samme koordinattransformasjon for trykkfokus. Test faktisk vindusmål, skjermtetthet, systeminnrykk og begge rotasjoner. [Unihertz om skjermen](https://www.unihertz.com/products/titan-2-elite) · [Erfaringene fra GCam-porten](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) |
| Kan den erstatte systemkameraet? | Den kan brukes fra appikonet og den programmerbare sideknappen. Fra Android 11 er generelle opptaksforespørsler fra nyere apper normalt forbeholdt forhåndsinstallerte kameraapper. En ekstern app kan velge TitanCam eksplisitt. [Android om systemets standardkamera](https://developer.android.com/about/versions/11/behavior-changes-11#media-intent-actions) |
| Hva endrer Android 17? | Unihertz rullet ut Android 17 til standardmodellen i desember 2026. Oppdateringsloggen bekrefter ingen endring i tele-tilgang. Andre eiere rapporterer også at Android avviser Illuminati GCam som en eldre app. Den nøyaktige installasjonsårsaken krever APK-ens manifest eller en installasjonslogg. TitanCam er bygget med mål-API 36 og eget pakkenavn. [Unihertz om OTA](https://www.unihertz.com/blogs/news/titan-2-elite-upgrades-to-android-17) · [GCam-tråden](https://www.reddit.com/r/unihertz/comments/1vzxax6/gcam_port_for_the_unihertz_titan_2_elite_square/) · [Android om min- og mål-SDK](https://developer.android.com/guide/topics/manifest/uses-sdk-element) |

### Første målinger på Android 17

- Fastvare `Titan 2 Elite_V02.00.09` oppgir modellnavnet `Titan 2`. ADB målte et fysisk panel på 1080 × 1200 med aktiv oppløsning 1076 × 1200.
- Kameratjenesten rapporterte to offentlige kameraer og to systemkameraer. Hovedkameraet har 5,59 mm brennvidde, frontkameraet har 2,31 mm, systemkameraet med tele har 6,80 mm, og det logiske kameraet med de to bakre sensorene er også systemreservert. Det offentlige hovedkameraet rapporterte manuell sensorstyring, men ingen egen AE-prioritetsmodus for lukkertid og ingen aktiv optisk stabilisering i Camera2.
- To JPEG-bilder i innelys med den eldre kamera-API-en ble lagret ved 8192 × 6144, omtrent 1/14 s og ISO 2226–2235. Tre JPEG-bilder i vanlig Camera2-modus brukte ca. 1/15–1/17 s og ISO 1897–2549. To av de tre Camera2-bildene rapporterte at kontinuerlig AF ikke hadde funnet fokus, mens det tredje rapporterte fokuslås.
- Et 1080p-klipp på 13,7 sekunder med den eldre kamera-API-en hadde 182 videobilder, omtrent 13,4 bilder/s i snitt. Et Camera2-klipp på under ett sekund lå nær 30 bilder/s. Hovedkameraet annonserer også en fast 30 bilder/s-modus. Det korte klippet bør følges opp med et lengre Camera2-opptak.
- Før oppdateringen valgte kameraet 1/15–1/17 s selv med bevegelsesmodusen slått på. To bilder med bevegelsesmodusen i 0.1.1 ble faktisk lagret ved 7,50 ms (omtrent 1/133 s) og ISO 19 200. Det var sensorens rapporterte ISO-grense og ga en eksponering omtrent åtte ganger kortere ved tilsvarende lys. Fastvaren rapporterte `FLASH_REQUIRED` under målingen selv med blitsen av. Autofokus rapporterte fortsatt `PASSIVE_UNFOCUSED` for begge bildene.
- Et fysisk knappetrykk ble registrert med Linux-tastekode 249. Fastvarens tastetabell mapper koden til `FUNC1`. TitanCam logget ingen standard kamera- eller fokustast for dette trykket. Telefonen har egne handlinger for kort trykk, dobbelttrykk og langt trykk via Unihertz' snarveiinnstillinger.

## Sammenligning på telefonen

1. Start med Unihertz-kameraet og TitanCam på 1×. Bruk samme utsnitt, lys, oppgitt bildeoppløsning og JPEG. Gjenta i dagslys og normalt innelys. Ta minst ti bilder med hver innstilling av et motiv som beveger seg omtrent like raskt. Sammenlign andelen skarpe bilder og EXIF-feltene Exposure Time og ISO. Ved behov, mål forsinkelse og tid til neste bilde med video fra en annen enhet. Lyd og UI-animasjoner alene angir ikke eksponeringsøyeblikket.
2. Gjenta med **Frys bevegelse** og blits av. Blir statiske detaljer skarpe mens motivet har striper i bevegelsesretningen, se på lukkertiden. Er bakgrunnen skarp mens hele motivet er ute av fokus, test trykkfokus og Open Cameras **Optimise focus for → Quality**. Sammenlign med **Latency** for å se om fokusgevinsten er verdt eventuell forsinkelse.
3. Sammenlign 1× og 2× på et fjernt motiv i dagslys. Kontroller brennvidde og aktiv fysisk ID i rapporten sammen med EXIF og synsfeltet. Gjenta test av nærgrense med Unihertz-kameraet på flere avstander. Veksle mellom kameraappene, så bare én holder kameraet åpent.
4. Sjekk at trykkfokus ved kantene treffer riktig motiv, at utsnittet er det samme i søker og JPEG, og at mellomromstasten bare tar ett bilde per trykk. Sjekk stående og liggende, frontkamera, avspilling og 1080p video før høyere opptaksmoduser.

For stillestående motiver og lite lys bør HDR, nattmodus og leverandørens Camera2-utvidelser vurderes med separate prøvebilder. De tilgjengelige utvidelsene varierer fra kamera til kamera. Før mer avansert bildebehandling prioriteres bør vi måle hvilke moduser som gir flest skarpe bilder på telefonen. [Android om kamerautvidelser](https://developer.android.com/media/camera/camera-extensions)

## Test med USB-feilsøking

Med telefonen opplåst og USB-feilsøking godkjent kan utviklingsbygget følges med `adb -d logcat -v time -s TitanCam:D`. På fastvare som filtrerer bort debugmeldinger kan den aktuelle sesjonen aktivere bare app-taggen med `adb -d shell setprop log.tag.TitanCam D`. Loggen viser standard kameratast og fokustast når appen mottar dem, forespurt opptak, Camera2-resultat og start/stopp for video. En knapp som telefonen bruker til å åpne en app kan bli håndtert før TitanCam mottar en tastehendelse. Prøv knappen både fra startskjermen og mens TitanCam er åpen. Bruk et testmotiv når bilder eller video skal sammenlignes.

## Bygg og lisens

Bygg med JDK 17 og Android SDK 36.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

APK-en ligger i `app/build/outputs/apk/debug/app-debug.apk`. Denne testversjonen er signert med byggemiljøets debug-nøkkel.

Basert på [Open Camera 1.57, commit 9f586f34](https://sourceforge.net/p/opencamera/code/ci/9f586f341547e26444860fbbc3bd223ffd9b4796/tree/). Open Camera er © Mark Harman. TitanCam videreføres under [GPL v3 eller nyere](gpl-3.0.txt). Se [upstream-notatene](opencamera_source.txt) og de opprinnelige lisensfilene for kilde og tredjepartsattribusjon.
