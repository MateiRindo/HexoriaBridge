
package com.hexoria.bridge;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Inventário somente de leitura de um Resource Pack Java.
 * Não altera os arquivos originais.
 */
public final class PackScanner {

    public PackScanner(HexoriaBridge plugin) {
        // Mantém compatibilidade com a inicialização atual.
    }

    public ScanResult scan(File root) {
        List<String> findings = new ArrayList<>();
        Set<String> namespaces = new LinkedHashSet<>();

        if (root == null || !root.exists() || !root.isDirectory()) {
            return ScanResult.invalid(
                "Pasta não existe ou não é diretório: " + root
            );
        }

        Path base = root.toPath().toAbsolutePath().normalize();

        int totalFiles = 0;
        int json = 0;
        int png = 0;
        int mcmeta = 0;
        int models = 0;
        int itemDefinitions = 0;
        int textures = 0;
        int blockstates = 0;
        int fonts = 0;
        int sounds = 0;
        int shaders = 0;
        long totalBytes = 0L;

        try (Stream<Path> paths = Files.walk(base)) {
            var iterator = paths.filter(Files::isRegularFile).iterator();

            while (iterator.hasNext()) {
                Path path = iterator.next();

                String relative = base.relativize(path)
                    .toString()
                    .replace('\\', '/');

                String lower = relative.toLowerCase(Locale.ROOT);

                totalFiles++;
                totalBytes += Files.size(path);

                String[] parts = lower.split("/");

                if (parts.length >= 2 && parts[0].equals("assets")) {
                    namespaces.add(parts[1]);
                }

                if (lower.endsWith(".json")) {
                    json++;

                    if (lower.contains("/models/")) models++;
                    if (lower.contains("/items/")) itemDefinitions++;
                    if (lower.contains("/blockstates/")) blockstates++;
                    if (lower.contains("/font/")) fonts++;
                    if (lower.contains("/sounds/")) sounds++;
                    if (lower.contains("/shaders/")) shaders++;

                } else if (lower.endsWith(".png")) {
                    png++;

                    if (lower.contains("/textures/")) textures++;

                } else if (lower.endsWith(".mcmeta")) {
                    mcmeta++;
                }
            }

        } catch (IOException exception) {
            findings.add("Falha ao ler arquivos: " + exception.getMessage());

            return new ScanResult(
                false, totalFiles, totalBytes,
                json, png, mcmeta, models,
                itemDefinitions, textures, blockstates,
                fonts, sounds, shaders,
                List.copyOf(namespaces),
                List.copyOf(findings)
            );
        }

        if (!Files.isRegularFile(base.resolve("pack.mcmeta"))) {
            findings.add("pack.mcmeta não encontrado na raiz.");
        }

        if (!Files.isDirectory(base.resolve("assets"))) {
            findings.add("Pasta assets/ não encontrada.");
        }

        if (namespaces.isEmpty()) {
            findings.add("Nenhum namespace encontrado em assets/<namespace>/.");
        }

        if (json == 0) {
            findings.add("Nenhum arquivo JSON encontrado.");
        }

        if (textures == 0) {
            findings.add("Nenhuma textura PNG encontrada em uma pasta textures.");
        }

        if (mcmeta > 0) {
            findings.add("Arquivos .mcmeta encontrados: animações precisam de tratamento específico.");
        }

        if (shaders > 0) {
            findings.add("Shaders encontrados: não são convertidos nesta etapa.");
        }

        findings.add(
            "Inventário estrutural somente: JSON, modelos e compatibilidade Bedrock ainda não foram validados."
        );

        return new ScanResult(
            true, totalFiles, totalBytes,
            json, png, mcmeta, models,
            itemDefinitions, textures, blockstates,
            fonts, sounds, shaders,
            List.copyOf(namespaces),
            List.copyOf(findings)
        );
    }

    public record ScanResult(
        boolean validDirectory,
        int totalFiles,
        long totalBytes,
        int jsonFiles,
        int pngFiles,
        int mcmetaFiles,
        int modelFiles,
        int itemDefinitionFiles,
        int textureFiles,
        int blockstateFiles,
        int fontFiles,
        int soundJsonFiles,
        int shaderJsonFiles,
        List<String> namespaces,
        List<String> findings
    ) {
        public static ScanResult invalid(String finding) {
            return new ScanResult(
                false, 0, 0L, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0,
                List.of(), List.of(finding)
            );
        }
    }
}
