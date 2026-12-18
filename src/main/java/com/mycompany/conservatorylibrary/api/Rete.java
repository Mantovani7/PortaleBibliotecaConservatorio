package com.mycompany.conservatorylibrary.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

final class Rete {

    private Rete() {
    }

    private static final String FIRMA = "BibliotecaConservatorioVR/1.0 (biblioteca@conservatorioverona.it)";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    static byte[] byteDi(String indirizzo) {
        try {
            HttpRequest richiesta = HttpRequest.newBuilder()
                    .uri(URI.create(indirizzo))
                    .header("User-Agent", FIRMA)
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<byte[]> risposta = CLIENT.send(richiesta, HttpResponse.BodyHandlers.ofByteArray());

            return risposta.statusCode() == 200 ? risposta.body() : null;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    static String testoDi(String indirizzo) {
        byte[] b = byteDi(indirizzo);
        return b == null ? null : new String(b, java.nio.charset.StandardCharsets.UTF_8);
    }
}
