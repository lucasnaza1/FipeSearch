package com.example.FipeSearch.model;

import com.fasterxml.jackson.annotation.JsonAlias;

public record Veiculo( @JsonAlias("code") String codFipe,
                       @JsonAlias("name") String nome){
}
