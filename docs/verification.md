# Verificació

Última passada completa: 2026-12-27.

## Automàtic

| Comprovació | Resultat |
| --- | --- |
| Tests unitaris (`./gradlew test`) | 126 passats |
| Tests d'instrumentació | 34 passats (els 26 primers, també sense xarxa) |
| Lint | 0 errors, 18 avisos (sobretot versions noves disponibles) |

Dispositiu: emulador API 37, 360 dp d'ample.

Què cobreixen els d'instrumentació:

- Recorregut A01–A06 i B01–B05 tocant la pantalla, sense so, amb un error a V/V.
- Una lliçó de cada itinerari avançat, amb so, i el cercle de quintes interactiu.
- Exportar i importar el progrés, amb el selector de fitxers del sistema simulat.
- Lliçó, error corregit i repàs de l'endemà en català, castellà i anglès.
- Rotació, canvi d'idioma amb una lliçó a mitges, fitxer malmès i escriptura a mitges.
- So: s'atura en sortir de l'app i quan una altra app demana l'àudio.
- Pantalles amb text al 100, 150 i 200 %, clares i fosques; àrees tàctils de 48 dp.

## A mà, a l'emulador

- Idioma: primera obertura en català, canvi i persistència.
- Reprendre una lliçó després de tancar el procés.
- Progressió: l'acord que sona és el que s'il·lumina.
- Lliçons C01–K05: llegida una mostra de preguntes i respostes de cada una.

## Pendent

- **Escolta real** en un mòbil, amb altaveu i auriculars. El so només s'ha comprovat
  per càlcul (volum, silencis, absència de clics) i perquè el reproductor funciona.
- **Desendollar els auriculars**: el codi ho gestiona, però no s'ha pogut provar.
- **TalkBack** en una sessió real. Només s'han comprovat les descripcions.
- **API 26 i 36**: no hi ha imatges instal·lades en aquest Mac.
- **Ergonomia**: mida de les tecles amb el dit i ús amb una sola mà.
