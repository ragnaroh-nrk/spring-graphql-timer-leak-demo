# Spring GraphQL timer leak demonstration

This project demonstrates a timer leak when using Spring GraphQL with Micrometer.

## The issue

When loading a query result using a dataloader, and the dataloader returns an empty map, the timer created for the 
dataloader will never be stopped.

## How to run

```shell
./gradlew bootRun
```

You can then execute the following GraphQL query (for a non-existing author ID):

```graphql
query {
    authorsByIds(ids: [999]) {
        id
        name
    } 
}
```

for instance using `curl`:

```shell
curl -X POST -H "Content-Type: application/json" -d '{"query": "query { authorsByIds(ids: [999]) { id name } }"}' http://localhost:8080/graphql
```

Then you'll see from the metrics that the authorsByIds dataloader timer is still active (and the `seconds_sum` metric is
continuously increasing), indicating a timer leak:

```shell
curl -X GET 'http://localhost:8080/actuator/prometheus?includedNames=graphql_dataloader_active_seconds' -s
```
