import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

public class Main{

    record Book(
            String id,
            String title,
            String author,
            String genre,
            BigDecimal price,
            boolean available
    ) {

        static String classifyByPrice(BigDecimal price){
            if(price.compareTo(new BigDecimal("500")) < 0){
                return "CHEAP";
            }

            if(price.compareTo(new BigDecimal("900")) <= 0){
                return "MEDIUM";
            }

            return "EXPENSIVE";
        }

        static BookSummaryDto toSummaryDto(Book book){
            String category = classifyByPrice(book.price());
            return new BookSummaryDto(book.title(), book.author(), category);
        }
    }

    record BookSummaryDto(
            String title,
            String author,
            String priceCategory
    ) {}

    record CatalogCounts(long totalBooks, long availableBooks) {}

    record GenreStats(long count, BigDecimal totalPrice) {}

    public static void main(String[] args) {
        List<Book> books = List.of(
                new Book("B1", "Clean Code", "Robert C. Martin", "Programming", new BigDecimal("650.00"), true),
                new Book("B2", "Effective Java", "Joshua Bloch", "Programming", new BigDecimal("850.00"), true),
                new Book("B3", "Designing Data-Intensive Applications", "Martin Kleppmann", "Architecture", new BigDecimal("1200.00"), false),
                new Book("B4", "Domain-Driven Design", "Eric Evans", "Architecture", new BigDecimal("950.00"), true),
                new Book("B5", "Atomic Habits", "James Clear", "Self-Help", new BigDecimal("450.00"), true),
                new Book("B6", "Deep Work", "Cal Newport", "Self-Help", new BigDecimal("400.00"), false),
                new Book("B7", "Sapiens", "Yuval Noah Harari", "History", new BigDecimal("550.00"), true),
                new Book("B8", "Guns, Germs, and Steel", "Jared Diamond", "History", new BigDecimal("500.00"), true),
                new Book("B9", "The Pragmatic Programmer", "Andrew Hunt", "Programming", new BigDecimal("750.00"), false),
                new Book("B10", "Panchatantra Pocket Guide", "Vishnu Sharma", "Classics", new BigDecimal("80.00"), true)
        );

        // 1. Total books & available books
        CatalogCounts catalogCounts = books.stream()
               .collect(Collectors.teeing(
                Collectors.counting(), 
                Collectors.filtering(Book::available, Collectors.counting()), 
                CatalogCounts::new));


        // 2. Average price
        BigDecimal totalPriceAll = books.stream()
           .map(Book::price)
           .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averagePrice = books.isEmpty()
           ? BigDecimal.ZERO
           : totalPriceAll.divide(
            BigDecimal.valueOf(books.size()),
            2,RoundingMode.HALF_UP); 

        // 3. Books grouped by genre (count + total price)
        Map<String, GenreStats> statsByGenre = books.stream()
                   .collect(Collectors.groupingBy(
                    Book::genre,
                    Collectors.teeing(
                        Collectors.counting(), 
                        Collectors.mapping(
                            Book::price, 
                            Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        ), 
                        GenreStats::new )
            ));

        
        // 4. Most expensive book per genre
        Map<String, Book> mostExpensiveByGenre = books.stream()
                   .collect(Collectors.groupingBy(
                    Book::genre,
                    Collectors.collectingAndThen(
                        Collectors.maxBy(Comparator.comparing(Book::price)), 
                        opt -> opt.orElseThrow())
            ));


        // 5. List<Book> -> List<BookSummaryDto>
        List<BookSummaryDto> summaryDtos = books.stream()
            .map(Book::toSummaryDto)
            .toList();
        
        // 6. Unique authors sorted
        List<String> uniqueSortedAuthors = books.stream()
                     .map(Book::author)
                     .distinct()
                     .sorted().
                     toList();
        
        // 7. Any book below 100 Rs?
        boolean anyBelow100 = books.stream()
                .anyMatch(book -> book.price()
                .compareTo(new BigDecimal("100")) < 0);

        System.out.println("Total & Available: " + catalogCounts);
        System.out.println("Average Price: " + averagePrice);
        System.out.println("Genre Stats (count + total price): " + statsByGenre);
        System.out.println("Most Expensive per Genre: " + mostExpensiveByGenre);
        System.out.println("Summary DTOs: " + summaryDtos);
        System.out.println("Unique Sorted Authors: " + uniqueSortedAuthors);
        System.out.println("Any book below 100 Rs? " + anyBelow100);
    }
}