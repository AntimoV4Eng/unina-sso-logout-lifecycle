# UNINA SSO Logout LifecycleAction

Modulo OSGi per Liferay DXP 7.4 che lascia invariato `${sign_out_url}` e si aggancia a `logout.events.post`.

## Flusso

1. Il tema invoca il normale `/c/portal/logout`.
2. Liferay elimina la sessione locale.
3. La LifecycleAction ricava e valida il virtual host corrente.
4. Redirect al logout Monokee.
5. Monokee inoltra al logout OpenAM tramite `goto`.
6. OpenAM ritorna alla home del dipartimento iniziale.

## Build e deploy

Copiare la directory in:

`LIFERAY_WORKSPACE/modules/unina-sso-logout-lifecycle`

Da root workspace:

```bash
./gradlew :modules:unina-sso-logout-lifecycle:deploy
```

Oppure compilare con:

```bash
./gradlew :modules:unina-sso-logout-lifecycle:jar
```

quindi copiare il JAR generato in `LIFERAY_HOME/osgi/modules`.

Note di build:

- `build.gradle` fissa `release.dxp.api` alla versione `7.4.13.u80` (`strictly`): il modulo resta compilato per DXP 7.4 (`javax.servlet`) anche se il workspace punta a un altro `liferay.workspace.product` (es. 2026.Q1, che usa `jakarta.servlet`). Un bundle compilato su u80 si risolve anche sugli update successivi della 7.4.
- Il bytecode è Java 11 (`options.release = 11`), compatibile con server 7.4 su Java 11 o 17.
- In 7.4 recenti `HttpUtil.encodeURL` non esiste più: si usa `URLCodec.encodeURL`.

## Configurazione

Control Panel > System Settings > Security Tools > UNINA SSO Logout

In alternativa, modificare il file di esempio
[`external-config/it.unina.sso.logout.configuration.UninaSsoLogoutConfiguration.config`](external-config/it.unina.sso.logout.configuration.UninaSsoLogoutConfiguration.config)
e copiarlo in `LIFERAY_HOME/osgi/configs` su ogni nodo interessato. Il nome
del file corrisponde al PID della configurazione OSGi. In un Liferay Workspace
si puo invece collocare il file in `configs/<ambiente>/osgi/configs` e
distribuirlo secondo la procedura dell'ambiente.

Le proprieta `monokeeLogoutUrl` e `openAmLogoutUrl` configurano gli endpoint;
`domainId` e `darkMode` configurano i relativi parametri. `allowedHosts` e
un array di hostname consentiti, senza protocollo o percorso: l'URL di
ritorno alla home viene costruito dalla richiesta solo per questi host.
Le modifiche alla configurazione vengono recepite dal componente attivo.

Valori predefiniti:

- Monokee logout URL: `https://nsso.unina.it/flow/auth/logout`
- domain ID: `61c47517-ae0e-412b-a1a4-653f407b64b6`
- OpenAM logout URL: `https://www.ssignon.unina.it/openam/UI/Logout`
- dark mode: `false`
- allowed hosts: i 26 virtual host dipartimentali (in System Settings si possono inserire uno per riga, oppure separati da virgola o `|`).

Gli attributi sono `required = false` di proposito: senza una configurazione salvata, il `Configurable` di bnd usa i default solo se l'attributo non è obbligatorio.

## Nessuna modifica al tema

Il tema deve continuare a usare:

```ftl
<a href="${sign_out_url}">${sign_out_text}</a>
```

## Collaudo

1. Deploy su un nodo o nell'intero cluster secondo la procedura applicativa adottata.
2. Verificare in Gogo Shell:

```text
scr:list | grep -i UninaSsoLogoutPostAction
```

3. Accedere su DIST.
4. Premere Esci.
5. Verificare il passaggio Monokee -> OpenAM -> home DIST.
6. Richiamare `/c/portal/login`: deve essere richiesta nuovamente l'autenticazione.
7. Ripetere su Farmacia e DEMI.

## Logging

Cercare:

```text
UNINA SSO logout enabled
Redirecting logout for host
Skipping external SSO logout for untrusted host
```

## Rollback

Rimuovere il JAR da `LIFERAY_HOME/osgi/modules` oppure fermare/disinstallare il bundle dalla Gogo Shell. Il pulsante Esci tornera al comportamento standard Liferay.

## Nota operativa

`service.ranking=1000` rende l'azione OSGi prioritaria fra componenti equivalenti. Se un'altra logout action esegue un redirect successivo, verificare l'header `Location` prodotto da `/c/portal/logout` e adeguare il ranking o la configurazione delle altre action.
