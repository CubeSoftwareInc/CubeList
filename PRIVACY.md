# Privacy / Privacidade — CubeList 0.1 beta 1

This note describes the Android source in this repository. Device settings, speech services and third-party policies may vary.

## English

**Local data.** The app stores lists, notes, prices, purchase history, pantry entries, a product catalog, preferences and the selected city in its private Android storage. It has no account or cloud sync. The manifest disables Android backup. Clearing app data or uninstalling can erase your information. Sharing a list sends plain text to an app you choose; it does not back up all data.

**Online lookups are on by default.** In Settings, turn off **Online queries** (Consultas online) to stop new product, online recipe and weather lookups in CubeList. The core list, pantry and four built-in recipes work offline. This switch does not control Android speech recognition, sharing, SDK diagnostics or your browser.

- **Barcodes:** camera permission is needed for scanning, not for manual entry. ML Kit reads codes locally. For an unknown product, the app can send the barcode and language code to [Open Food Facts](https://world.openfoodfacts.org/).
- **Recipes:** the app sends search terms to [TheMealDB](https://www.themealdb.com/). This can include a search triggered by a recipe request that has no local match. A separate browser search sends its query to Google when selected.
- **Weather:** [Open-Meteo](https://open-meteo.com/) receives a Brazilian city name for geocoding and coordinates for weather. Selecting approximate location requests permission and uses a recent cached position if available. CubeList does not request background location.
- **Translation:** Google Translate technology in [ML Kit](https://developers.google.com/ml-kit/terms) processes text on the device. Models may be downloaded over Wi-Fi. Google states that ML Kit can send usage and performance metrics and contact its servers for updates.
- **Dictation:** the Android speech service may use its provider's servers. Check that provider's settings and policy. You can type instead.
- **Notifications:** optional reminders for stock and expiry can show product names on your device. Check Android lock-screen settings.

## Português (Brasil)

**Dados locais.** O app guarda listas, notas, preços, histórico de compras, despensa, catálogo, preferências e a cidade escolhida no armazenamento privado do Android. Não há conta ou sincronização na nuvem. O manifesto desativa o backup do Android. Limpar os dados ou desinstalar pode apagar as informações. Compartilhar uma lista envia texto ao aplicativo que você escolher, mas não salva todos os dados.

**Consultas online vêm ativadas.** Em Ajustes, desative **Consultas online** para impedir novas pesquisas de produtos, receitas online e clima no CubeList. A lista, a despensa e as quatro receitas locais funcionam sem internet. Esse controle não desativa o reconhecimento de voz do Android, o compartilhamento, os diagnósticos de bibliotecas ou o navegador.

- **Códigos de barras:** a câmera é necessária para escanear, não para digitar. O ML Kit lê o código no aparelho. Para produtos desconhecidos, o app pode enviar o código de barras e o idioma ao [Open Food Facts](https://world.openfoodfacts.org/).
- **Receitas:** os termos de busca vão para o [TheMealDB](https://www.themealdb.com/). Uma solicitação de receita sem correspondência local também pode iniciar a busca. Ao escolher buscar no navegador, a consulta é enviada ao Google.
- **Clima:** o [Open-Meteo](https://open-meteo.com/) recebe o nome da cidade brasileira para localizar o município e as coordenadas para consultar a previsão. Se você optar pela localização aproximada, o app pede permissão e usa uma posição recente disponível no aparelho. Não pede localização em segundo plano.
- **Tradução:** o [ML Kit](https://developers.google.com/ml-kit/terms) usa a tecnologia do Google Tradutor no aparelho. Os modelos podem ser baixados por Wi-Fi. Segundo o Google, a biblioteca pode enviar métricas de desempenho e uso e consultar servidores para atualizações.
- **Ditado:** o serviço de voz do Android pode usar servidores do fornecedor. Consulte as configurações e a política desse serviço. Você também pode digitar.
- **Notificações:** os avisos opcionais de estoque e validade podem exibir nomes de produtos. Confira as opções da tela de bloqueio do Android.
