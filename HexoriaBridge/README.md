# HexoriaBridge 0.1.0

Primeiro esqueleto funcional para Paper 26.1.x.

## Requisitos
- Java 25 (Paper 26.1+)
- Gradle 8.14+ ou Gradle compatível com Java 25
- Paper 26.1.2
- Geyser-Spigot e Floodgate instalados separadamente

## Compilar
Na raiz do projeto:

```bash
gradle build
```

O JAR será criado em `build/libs/HexoriaBridge-0.1.0.jar`.

## Instalar
1. Faça backup do servidor de testes.
2. Copie o JAR para `plugins/`.
3. Reinicie o servidor.
4. Execute `/hbridge status`.
5. Coloque uma cópia de um Resource Pack Java em `plugins/HexoriaBridge/packs/`.
6. Execute `/hbridge scan`.

## Estado honesto da versão
Esta versão confirma a presença de Geyser/Floodgate e faz uma análise estrutural básica de arquivos de Resource Pack Java. Ela **não converte** modelos, texturas, fontes, animações ou manifests para Bedrock. Não distribua como conversor pronto.

## Próximas etapas
- Parser JSON robusto e inventário de assets.
- Conversão de texturas/modelos suportados para formato Bedrock.
- Geração de `manifest.json` e empacotamento `.mcpack`.
- Integração com a Custom Items API do Geyser, seguindo a versão instalada.
