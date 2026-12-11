# Moeda Sábia — Android 1.3.0

Aplicação Android em português de Portugal, sem API OpenAI, conta adicional ou servidor. A análise é feita na aplicação oficial ChatGPT, usando a conta da pessoa que a utiliza. O único acesso direto à rede desta app é a consulta de versões e download do APK no GitHub público.

## Funcionalidades
- Três fotografias em resolução original: frente, verso, bordo; repetir cada foto sem apagar a anterior se a captura for cancelada.
- Montagem com as três vistas e instruções incorporadas; partilha de imagens e pergunta pela folha de partilha Android. A pergunta também é copiada para a área de transferência. Pode partilhar as fotos separadamente. No Android 10+, pode guardar a montagem na galeria se o ChatGPT não aceitar a partilha.
- Coleção privada no telemóvel, com datas, fotografias e notas (colar manualmente a resposta do ChatGPT). Sem transmissão automática de resultados para a coleção.
- Verificação de versão no GitHub Releases, download por HTTPS, verificação SHA-256 fornecida pelo GitHub, ID, versionCode e certificado de assinatura. Instalação com confirmação do Android.

## Assinatura permanente (uma única vez, antes de instalar a versão final)
Com Java 17 disponível, executar localmente:

```sh
keytool -genkeypair -v -keystore moeda-release.jks -storetype JKS -alias moeda -keyalg RSA -keysize 3072 -validity 10000
```

Guardar cópia segura do keystore e das palavras-passe fora do GitHub. Em PowerShell, na pasta da chave, copiar a chave em base64 para a área de transferência:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\moeda-release.jks))) | Set-Clipboard
```

Em Settings > Secrets and variables > Actions > New repository secret, criar:
- MOEDA_KEYSTORE_B64 (colar o base64)
- MOEDA_STORE_PASSWORD (palavra-passe do ficheiro)
- MOEDA_KEY_ALIAS (moeda)
- MOEDA_KEY_PASSWORD (palavra-passe da chave)

Não enviar as palavras-passe ou o conteúdo da chave pelo chat. Para publicar a primeira versão, criar uma tag após configurar os secrets:

```sh
git tag v1.0.0
git push origin v1.0.0
```

O GitHub Actions compila, verifica a assinatura e publica o APK e ficheiro SHA256 na release. Instalar Moeda-Sabia.apk a partir de Releases. Não instalar o artefacto debug. Pode ser necessário autorizar o navegador a instalar APKs. O atualizador da aplicação pedirá a sua própria autorização de instalação na primeira atualização.

## Versões futuras
Manter sempre applicationId pt.danbar.moedasabia e a mesma chave privada. Aumentar versionCode e versionName no app/build.gradle, fazer commit/push e criar a tag correspondente. Exemplo: versionCode 2, versionName 1.0.1, tag v1.0.1. A app consulta apenas releases estáveis e exige o digest SHA-256 do APK no JSON da release. Se não estiver disponível, não instala automaticamente; pode instalar manualmente o APK oficial assinado após verificar o hash. Nunca desinstalar para atualizar.

## Compilar localmente
Android SDK 35, JDK 17 e Gradle 8.9. Com Gradle instalado: gradle :app:assembleDebug :app:lintDebug. O workflow instala Gradle sem depender de um wrapper.

## Testes necessários
- Captura, cancelamento e repetição; rotação; coleção e notas.
- ChatGPT oficial: confirmar se a partilha entrega imagens e texto. Caso não entregue o texto, colar a pergunta. Caso não entregue as imagens, guardar a montagem e anexá-la pela galeria (Android 10+). Confirmar envio manual. A aplicação não tem acesso à resposta do ChatGPT; guardar manualmente na coleção.
- Atualização com a mesma chave; dados persistem; recusar APK adulterado, pacote diferente, chave diferente e versões antigas.
- Verificar comportamento sem Internet, sem ChatGPT instalado e sem permissão de instalação.

Estado: código-fonte preparado; compilação e testes de dispositivo ainda por confirmar. A avaliação é indicativa, não certifica autenticidade ou valor; não limpar moedas antigas.

## Novidades 1.1.0
Importação da resposta copiada, ficha HTML local com fotografias, exportação PDF pelo diálogo de impressão Android e coleção visual com título e valor. Avaliações anteriores são renderizadas sem migração destrutiva.

## Novidades 1.2.0 — Easy Return
Manual integrado; instrução de cópia no final da avaliação; referência única associada à moeda consultada; deteção da resposta copiada ao regressar à app em primeiro plano, com confirmação e fotografia antes de guardar. Se a referência não for devolvida, a importação manual continua disponível. Não há acesso ao clipboard em segundo plano. Testar no Android real com o ChatGPT.

## Novidades 1.3.0 — Simple Menu
Menu principal com A minha coleção, Nova Moeda, Ajuda e Verificar Atualizações. Rodapé com versão e Daniel Barradas, com dedicatória à sogra. Captura em página separada; ficha com pré-visualização de impressão/guardar PDF, mais opções, apagar com confirmação e voltar à coleção. Rascunhos fotografados continuam na coleção. Mesma assinatura e armazenamento.
