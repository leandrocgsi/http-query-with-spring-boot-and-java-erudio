package br.com.erudio.data.dto.request;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.Objects;

public class BookFilterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Size(max = 180)
    private String author;

    @Size(max = 250)
    private String title;

    @PositiveOrZero
    private Double minPrice;

    @PositiveOrZero
    private Double maxPrice;

    public BookFilterDTO() {}

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BookFilterDTO filter = (BookFilterDTO) o;
        return Objects.equals(getAuthor(), filter.getAuthor()) && Objects.equals(getTitle(), filter.getTitle()) && Objects.equals(getMinPrice(), filter.getMinPrice()) && Objects.equals(getMaxPrice(), filter.getMaxPrice());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getAuthor(), getTitle(), getMinPrice(), getMaxPrice());
    }
}
