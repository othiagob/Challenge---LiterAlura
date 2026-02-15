package com.literalura.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResultadoBusca {

    private List<LivroDTO> results;

    public ResultadoBusca() {
    }

    public ResultadoBusca(List<LivroDTO> results) {
        this.results = results;
    }

    public List<LivroDTO> getResults() {
        return results;
    }

    public void setResults(List<LivroDTO> results) {
        this.results = results;
    }

    @Override
    public String toString() {
        return "ResultadoBusca{" +
                "results=" + results +
                '}';
    }
}

