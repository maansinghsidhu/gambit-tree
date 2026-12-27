# GambitTree — Árvore de repertório de xadrez offline, treino SM-2 e caderno de novidades

**GambitTree** (`com.northfield.gambittree`) é um estúdio de repertório de aberturas de xadrez offline, construído com Kotlin nativo, Jetpack Compose, Material 3, Room e gráficos personalizados `Canvas` do Compose.

## Principais recursos
- **Tabuleiro e árvore de variações recolhível de painel duplo**: Tabuleiro de xadrez vetorial interativo vinculado a um gráfico de árvore PGN recolhível com zoom por pinça (`VariationTreeCanvas`).
- **Motor de xadrez e PGN em Kotlin puro**: Validação completa de lances legais, análise FEN, importação/exportação PGN com variações aninhadas RAV `( ... )`, anotações NAG (`!`, `?`, `!!`, `!?`), desenho de setas táticas e detecção determinística de transposições Zobrist de 64 bits.
- **Treinador de linhas com repetição espaçada SM-2**: Treine linhas de brancas ou pretas pendentes com respostas automáticas do oponente, dicas, acompanhamento de sequência e agendamento de intervalos.
- **Android Share Target e widget Glance**: Receba arquivos `.pgn` ou texto PGN diretamente de qualquer app por meio da folha de compartilhamento do Android, além de um widget de tela inicial Jetpack Glance para treinos diários com um toque.
- **Recursos Pro (Google Play Billing v8)**:
  - Livros de repertório ilimitados e matriz completa de transposição e mapa de calor de precisão por variação.
  - **Gemini 2.5 Flash** (`com.google.firebase:firebase-ai`) anotador estratégico de rupturas de peões e avisos de armadilhas (com suporte heurístico posicional offline determinístico).
  - Livreto de estudo de aberturas em PDF personalizado e exportação ZIP de vários capítulos PGN/CSV.
  - Backup opcional em nuvem multidispositivo usando Google Credential Manager + Firebase Auth com escopo de locatário + Cloud Firestore com nome.

## Compilar a partir do código-fonte
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## Privacidade
A edição de repertórios, o parsing PGN e o treino SM-2 rodam 100% offline no dispositivo, sem anúncios e sem login obrigatório. Consulte [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md).
