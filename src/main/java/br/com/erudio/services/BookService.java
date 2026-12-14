package br.com.erudio.services;

import br.com.erudio.data.dto.BookDTO;
import br.com.erudio.data.dto.request.BookFilterDTO;
import br.com.erudio.exception.BadRequestException;
import br.com.erudio.exception.RequiredObjectIsNullException;
import br.com.erudio.exception.ResourceNotFoundException;
import br.com.erudio.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static br.com.erudio.mapper.ObjectMapper.parseListObjects;
import static br.com.erudio.mapper.ObjectMapper.parseObject;

@Service
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    @Autowired
    private BookRepository repository;

    public BookDTO findById(Long id) {
        logger.info("Finding one book!");
        var entity = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No records found for this ID!"));
        return parseObject(entity, BookDTO.class);
    }

    public List<BookDTO> search(BookFilterDTO filter) {

        if (filter == null) throw new RequiredObjectIsNullException();
        if (priceRangeIsInvalid(filter)) throw new BadRequestException("The minimum price cannot be greater than the maximum price!");
        logger.info("Searching books!");
        var books = repository.findByFilter(
                filter.getAuthor(),
                filter.getTitle(),
                filter.getMinPrice(),
                filter.getMaxPrice()
        );
        return parseListObjects(books, BookDTO.class);
    }

    private static boolean priceRangeIsInvalid(BookFilterDTO filter) {
        return filter.getMinPrice() != null &&
                filter.getMaxPrice() != null &&
                filter.getMinPrice() > filter.getMaxPrice();
    }
}
