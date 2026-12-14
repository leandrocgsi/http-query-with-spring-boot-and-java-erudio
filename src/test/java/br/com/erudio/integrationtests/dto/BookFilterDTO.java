package br.com.erudio.integrationtests.dto;

public record BookFilterDTO(String author, String title, Double minPrice, Double maxPrice) {}
