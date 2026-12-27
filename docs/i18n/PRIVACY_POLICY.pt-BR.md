# Política de privacidade — GambitTree

**Data de vigência:** 27 de dezembro de 2026
**Desenvolvedor:** Northfield Software LTD (Maani Singh)
**E-mail de contato:** maanindersinghsidhu@gmail.com
**Endereço:** 89 Queens Head Road, Birmingham, UK
**URL da política pública:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. Arquitetura offline e dados locais
O GambitTree armazena seus livros de repertório de aberturas de xadrez, árvores de lances PGN, notas de novidades e estatísticas de revisão de repetição espaçada SM-2 localmente no seu dispositivo usando Android Room e DataStore. Você pode construir, importar, exportar e treinar repertórios totalmente offline sem criar uma conta.

## 2. Sincronização opcional em nuvem e Google Sign-In
Se você optar por entrar com o Google em **Configurações e sincronização** para fazer backup do seu repertório Pro em vários dispositivos, o GambitTree usa o Google Credential Manager e o Firebase Authentication (isolado por locatário em `fleet-03-maani` / `gambit-tree-bpjcv`) para autenticar sua conta e armazenar seus registros de repertório criptografados em trânsito no seu caminho do Cloud Firestore específico do usuário (`/users/{uid}/...`). Você pode excluir os dados ou interromper a sincronização a qualquer momento.

## 3. Firebase AI Logic (Gemini 2.5 Flash)
Quando você toca em **Plano de abertura com IA** (Pro), o GambitTree envia apenas a posição FEN de xadrez selecionada, os lances do ramo PGN e a perspectiva do lado para o Gemini 2.5 Flash via Firebase AI Logic para gerar planos de abertura, rupturas de peões e avisos de armadilhas. Nenhuma informação de identidade pessoal é incluída na consulta de xadrez.

## 4. Compras no aplicativo (Google Play Billing)
Assinaturas e desbloqueios vitalícios são processados com segurança pelo Google Play Billing. A Northfield Software LTD não coleta nem armazena detalhes de cartões de pagamento.

## 5. Publicidade e rastreadores de terceiros
O GambitTree contém **zero anúncios**, **zero SDKs de publicidade** e **zero rastreadores de análise comportamental**.

## 6. Permissões
O GambitTree solicita zero permissões sensíveis em tempo de execução (sem localização, câmera, microfone, contatos ou permissões de armazenamento externo).

## 7. Exclusão de dados e contato
Para solicitar a exclusão de dados opcionais de backup em nuvem ou fazer perguntas sobre privacidade, envie um e-mail para **maanindersinghsidhu@gmail.com**.
