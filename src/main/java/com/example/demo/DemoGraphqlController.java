package com.example.demo;

import org.dataloader.DataLoader;
import org.jspecify.annotations.Nullable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.BatchLoaderRegistry;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Controller
public class DemoGraphqlController {

    public record Author(String id, String name) {}

    private final List<Author> authors = List.of(
            new Author("1", "Author 1"),
            new Author("2", "Author 2"),
            new Author("3", "Author 3")
    );

    public DemoGraphqlController(BatchLoaderRegistry batchLoaderRegistry) {
        batchLoaderRegistry
                .forTypePair(String.class, Author.class)
                .registerMappedBatchLoader((ids, _) -> Mono
                        .fromCallable(() -> authors.stream()
                                .filter(author -> ids.contains(author.id))
                                .collect(Collectors.toMap(Author::id, author -> author)))
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    @QueryMapping
    public CompletableFuture<List<@Nullable Author>> authorsByIds(@Argument List<String> ids,
                                                                  DataLoader<String, @Nullable Author> authorByIdLoader) {
        return authorByIdLoader.loadMany(ids);
    }

}
