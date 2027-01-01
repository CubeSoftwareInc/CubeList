# Contributing / Como contribuir

English and Brazilian Portuguese are welcome. / Você pode escrever em português ou inglês.

## First contribution / Primeira contribuição

1. Check [open issues](https://github.com/CubeSoftwareInc/CubeList/issues) and describe the problem before starting a large change. / Consulte as issues e combine mudanças maiores antes de começar.
2. Fork the project, create a branch and keep the change focused. / Faça um fork e crie uma branch com uma mudança por vez.
3. Follow the [build guide](docs/BUILD.md). Run the tests and describe what you actually verified. / Siga o guia de compilação, execute os testes e informe o que verificou.
4. Open a pull request with screenshots of sample data for UI changes. / Abra um pull request. Se alterou a interface, anexe capturas com dados fictícios.

## Translation / Tradução

Edit the language file in `app/src/main/assets/i18n/`. Use UTF-8, one key and one translation separated by a tab per line. Preserve keys, `@` prefixes, `#` placeholders and their order. Portuguese is the source language. Test text wrapping and, for Arabic and Urdu, right-to-left layout.

Edite o arquivo do idioma nessa pasta. Mantenha UTF-8, uma chave e uma tradução por linha, separadas por tabulação. Preserve as chaves em português, o prefixo `@` e a ordem dos campos `#`. Confira quebras de linha e a leitura da direita para a esquerda em árabe e urdu.

Run / Execute: `bash gradlew :app:testDebugUnitTest --tests '*LanguageTest'` (Windows: `.\gradlew.bat :app:testDebugUnitTest --tests "*LanguageTest"`).

## Keep private data out / Preserve a privacidade

Do not submit signing files, private tokens, real shopping lists or user recordings. Cite the author and license of third-party materials and include the required notices. Check [the project license](LICENSE) and [third-party terms](THIRD_PARTY.md) first.

Não envie chaves, tokens, listas reais ou gravações pessoais. Se usar material de terceiros, informe a autoria, a licença e os créditos exigidos. Consulte a licença e os termos dos componentes antes de contribuir.
