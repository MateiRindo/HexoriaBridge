package com.hexoria.bridge;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class PackScanner {
    private final HexoriaBridge plugin;

    public PackScanner(HexoriaBridge plugin) {
        this.plugin = plugin;
    }

    public ScanResult scan(File root) {
        List<String> findings = new ArrayList<>();
        if (!root.exists() || !root.isDirectory()) {
            return new ScanResult(false, 0, 0, List.of("Pasta não existe ou não é diretório: " + root));
        }

        File[] files = root.listFiles();
        if (files == null) {
            return new ScanResult(false, 0, 0, List.of("Não foi possível listar a pasta."));
        }

        int json = 0;
        int png = 0;
        int mcmeta = 0;
        int models = 0;
        int textures = 0;
        for (File file : files) {
            if (file.isDirectory()) {
                ScanResult child = scan(file);
                json += child.jsonFiles();
                png += child.pngFiles();
                mcmeta += child.mcmetaFiles();
                models += child.modelFiles();
                textures += child.textureFiles();
                findings.addAll(child.findings());
                continue;
            }
            String path = root.toPath().relativize(file.toPath()).toString().replace('\\', '/').toLowerCase();
            if (path.endsWith(".json")) {
                json++;
                if (path.contains("/models/") || path.startsWith("models/")) models++;
            } else if (path.endsWith(".png")) {
                png++;
                if (path.contains("/textures/") || path.startsWith("textures/")) textures++;
            } else if (path.endsWith(".mcmeta")) {
                mcmeta++;
                findings.add("Animações/metadados .mcmeta exigem conversão específica: " + file.getName());
            }
        }

        if (json == 0) findings.add("Nenhum arquivo JSON encontrado; confirme se esta é a raiz do Resource Pack.");
        if (textures == 0) findings.add("Nenhuma textura PNG encontrada dentro de uma pasta textures.");
        findings.add("Verificação estrutural בלבד: não valida sintaxe JSON, shaders, modelos ou equivalência Bedrock.");
        return new ScanResult(true, json, png, mcmeta, models, textures, List.copyOf(findings));
    }

    public record ScanResult(boolean validDirectory, int jsonFiles, int pngFiles, int mcmetaFiles,
                             int modelFiles, int textureFiles, List<String> findings) {
        public ScanResult(boolean validDirectory, int jsonFiles, int pngFiles, List<String> findings) {
            this(validDirectory, jsonFiles, pngFiles, 0, 0, 0, findings);
        }
    }
}
