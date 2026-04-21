# 👑 BN Tender System — "Buyer is King" Marketplace

## 📖 Project Overview
The **BN Tender System** represents a paradigm shift from traditional "add-to-cart" e-commerce. Instead of buyers hunting through endless catalogs to find the best deal, this system implements a **reverse-auction / tender marketplace**. 

In the "Buyer is King" model:
1. The **Buyer** broadcasts exactly what they want in natural language (e.g., *"nasi goreng 2 es teh 1"*).
2. The **Sellers** monitor the active tender board and manually submit custom bids matching the request with their own unique products, ratings, and competitive prices.
3. The **Recommendation Engine** instantly evaluates all submitted bids using a value-to-price algorithm, highlighting the **King's Choice** globally across the platform.

This creates a dynamic, highly competitive ecosystem where sellers are forced to offer the highest value-for-money to win the buyer's order.

---

## 🏗️ Object-Oriented Programming (OOP) Architecture

This project was built from the ground up using core Object-Oriented Programming principles. By modeling the code after real-world marketplace entities, the system remains scalable, maintainable, and highly robust.

### 1. Classes & Object Modeling (Abstraction)
The digital marketplace is abstracted into definitive Java classes that represent real-world physical boundaries:
* **`BuyerRequest`**: Represents the raw human input and the parsed items the buyer desires.
* **`Seller`**: Acts as the vendor identity (contains Name, Rating, Accent Color).
* **`Offer`**: Represents a specific product bid (relates a `Seller` to a Product Name and Price).
* **`Order`**: A finalized transaction representing the historical receipt of purchase.

### 2. Encapsulation & Data Protection
Encapsulation is strictly enforced. Internal system states cannot be tampered with directly:
* **Private State**: Data such as the `history` list in `OrderHistoryService` or `activeBidders` in `TenderService` are declared `private`.
* **Immutable Collections**: When the UI asks the service for data, the system returns `Collections.unmodifiableList(activeBidders)`. This ensures that a UI component cannot accidentally delete or modify critical business data without passing through proper service methods like `submitOffer()`.

### 3. Composition & Aggregation
Rather than building massive god-classes, the objects are constructed like building blocks (Composition/Aggregation):
* A `CartItem` *has an* `Offer` inside of it. 
* A `SellerPackage` *groups together* multiple `OfferSelections`.
* An `Order` *is composed of* a `BuyerRequest` and a `List<CartItem>`. 
This allows the Recommendation Engine to cleanly package diverse items together into a final receipt.

### 4. Separation of Concerns (MVC / Domain Driven)
The system fundamentally applies the **Single Responsibility Principle (SRP)** by separating logic into precise packages:
* **Models (`/model`)**: Pure data structures. They know nothing about the UI or how math is calculated.
* **Services (`/service`)**: The "Brain" of the operation. `RecommendationEngine` strictly handles math logic. `TenderService` strictly keeps track of who is bidding. `InputParserService` strictly handles string-to-object translation.
* **Views (`/ui`)**: Pure graphical components (JavaFX). The `SellerTerminalPanel` handles drawing buttons and colors, but relies entirely on `TenderService` to actually execute the data logic.

---

## 🌟 Why is this Concept Powerful?

1. **The Ultimate Value for the Buyer**: E-commerce typically burdens the user with price-matching. The BN Tender System algorithmically calculates `(Rating / Price) * weight`, ensuring the buyer mathematically receives the best quality item for the lowest amount of money automatically.
2. **Interactive Real-Time Bidding**: The architecture is designed via **Event Listeners** (`Runnable` triggers in `TenderService`). When a seller types in a bid on their Terminal, the central Recommended panel redraws in milliseconds, creating high-pressure, gamified competition.
3. **Decoupled Workflows**: By separating the "Tender Request", the "Bid", and the "Purchase" into distinct Java Services, the app can easily be scaled into a real Client-Server network in the future without changing the core domain models.

---

## 🚀 How to Run

### Requirements
* **Java**: JDK 17 or higher
* **Maven**: Apache Maven wrapper is included.

### macOS / Linux
Open your terminal and run the included bash script:
```bash
chmod +x run.sh
./run.sh
```

### Windows
Double-click the included batch script or run it via CMD/PowerShell:
```cmd
run.bat
```

*Sit back, type a request, submit a bid, and let the algorithm do the rest!*
