package fr.tzoreol.tgwidgetsapi;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
public class WidgetsController {

    private final WebClient client = WebClient.create();

    @GetMapping(value = "/potAmount/{collector}", produces = MediaType.TEXT_PLAIN_VALUE)
    public Mono<String> getPotAmount(@PathVariable("collector") String collector) {
        URI uri = UriComponentsBuilder
                .fromUriString("https://mapage.telethon.fr/ajax/goal/peer")
                .queryParam("templatePeerId", "10014")
                .queryParam("templateCollectorId", collector)
                .queryParam("remaining", "92")
                .build()
                .toUri();

        return client.get()
                .uri(uri)
                .accept(MediaType.TEXT_HTML)
                .retrieve().bodyToMono(String.class)
                .map(html -> {
                    Pattern p = Pattern.compile("<strong class=\"sum-collector\">(\\d+) € collectés</strong>");
                    Matcher m = p.matcher(html);
                    if(m.find()) {
                        return m.group(1);
                    } else {
                        return "0";
                    }
                });
    }
}
