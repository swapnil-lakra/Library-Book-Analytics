# Library Book Analytics

A Java mini-project demonstrating idiomatic **Java Stream API** pipelines, multi-metric `Collectors.teeing` aggregations, genre-level grouping, and entity-to-DTO projection with `BigDecimal` monetary precision.

## Overview

`LibraryBookAnalyticsTask12` processes a catalog of `Book` records and computes operational and pricing insights in a clean, readable pipeline:

- **Inventory & Pricing Metrics:** Total books, available books (`available == true`), and average book price (`RoundingMode.HALF_UP`).
- **Genre Breakdown:** Per-genre book count, total price sum, and most expensive book using nested `groupingBy`, `teeing`, `mapping`, `reducing`, and `maxBy`.
- **Summary DTO Projection:** Converts `Book` records into `BookSummaryDto` (`title`, `author`, `priceCategory`) with price tiers (`CHEAP`, `MEDIUM`, `EXPENSIVE`).
- **Catalog Queries:** Extracts a sorted list of unique authors and checks whether any book is priced below `100` using short-circuiting `anyMatch`.

## Key Design Decisions

- **`BigDecimal` for Currency:** Avoids floating-point rounding drift in price sums, averages, and threshold comparisons.
- **`Collectors.teeing` for Combined Metrics:** Computes paired metrics (such as `totalBooks` + `availableBooks` and genre `count` + `totalPrice`) cleanly without repetitive stream setup.
- **DTO Separation & Price Bucketing:** Maps internal `Book` data into a lightweight `BookSummaryDto` with a dedicated `classifyPrice` helper (`< 500` -> `CHEAP`, `500..900` -> `MEDIUM`, `> 900` -> `EXPENSIVE`).

## Project Structure

```text
.
├── Main.java   # Domain records, stream analytics queries, and runner
└── README.md