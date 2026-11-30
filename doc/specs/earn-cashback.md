# Earn Cashback on Purchases — Example Mapping

**User story**

> As a customer
> I want to earn cashback on purchases

---

- Rule: Must earn cashback only when the customer is enrolled in the cashback program at the time of purchase
  - Example: The one where an enrolled customer buys a $100 item and earns cashback on it
  - Example: The one where a customer enrolls in the morning and earns cashback on a purchase made that afternoon
  - Counter-example: The one where a customer buys something, enrolls an hour later, and earns no cashback for that earlier purchase
  - Questions:
    - Is there a grace period for retroactive earning (e.g. purchases made up to 7 days before enrolling)?
    - Does a suspended or closed account stop earning immediately, or only on purchases made after the change?

- Rule: Should calculate cashback as a percentage of the eligible purchase amount
  - Example: The one where a $200 purchase at a 2% rate earns $4.00 cashback
  - Example: The one where a $59.90 purchase at a 5% rate earns $2.99 cashback (rounded down)
  - Counter-example: The one where a $0.10 purchase at 2% earns $0.00 because the amount rounds down to zero
  - Questions:
    - Do we round down, round half-up, or keep fractions of a cent?
    - Is cashback calculated before or after taxes and shipping?
    - Is it calculated on the amount after discounts and coupons, or on the list price?

- Rule: Should apply different cashback rates by merchant or product category
  - Example: The one where groceries earn 1% and electronics earn 3% on the same day
  - Example: The one where a partner merchant offers a promotional 10% rate for one week
  - Counter-example: The one where a basket mixes groceries and electronics, and each item earns at its own category rate, not a single blended rate
  - Questions:
    - When a category rate and a merchant promotion both apply, does the higher rate win or do they stack?
    - Which rate applies if it changes between purchase and confirmation: the rate at purchase or at confirmation?

- Rule: Must exclude ineligible items and payment methods from earning
  - Example: The one where buying a gift card earns no cashback
  - Example: The one where a purchase paid partly with existing cashback balance earns only on the part paid with money
  - Counter-example: The one where a customer buys a gift card and later uses it to buy a $50 item, and that $50 purchase does earn cashback (earning happens once, at spend time)
  - Questions:
    - What is the full list of excluded items (gift cards, fees, subscriptions, alcohol, tobacco)?
    - Do purchases paid with loyalty points count as eligible?

- Rule: Should require a minimum purchase amount to earn cashback
  - Example: The one where a $10.00 purchase with a $10.00 minimum earns cashback
  - Example: The one where a $25 purchase with a $10 minimum earns cashback on the full $25
  - Counter-example: The one where a $9.99 purchase earns nothing, and two separate $9.99 purchases on the same day are not combined to reach the minimum
  - Questions:
    - Is the minimum checked before or after discounts?
    - Is there a minimum at all, or is this only for specific merchants?

- Rule: Must cap the cashback a customer can earn per purchase and per month
  - Example: The one where a $5,000 purchase at 2% would earn $100 but is capped at $50 per purchase
  - Example: The one where a customer has earned $195 this month, the monthly cap is $200, and the next purchase earns only $5
  - Counter-example: The one where a customer hits the monthly cap on the 31st and earns normally again on the 1st of the next month
  - Questions:
    - Is "month" a calendar month or a rolling 30 days?
    - Does the cap use the customer's time zone or the system's?
    - Do promotional bonuses count toward the cap?

- Rule: Should keep cashback as pending until the purchase can no longer be returned
  - Example: The one where cashback shows as pending right after purchase and becomes available after the 30-day return window
  - Example: The one where a merchant confirms delivery and cashback becomes available after that merchant's 7-day window
  - Counter-example: The one where a customer cannot spend pending cashback, even though it already appears in their balance
  - Questions:
    - Is the pending period fixed for everyone or set per merchant?
    - What happens to pending cashback if the customer leaves the program?

- Rule: Must reverse cashback when a purchase is refunded or cancelled
  - Example: The one where a full refund cancels all pending cashback for that purchase
  - Example: The one where returning one of three items reduces the cashback proportionally
  - Counter-example: The one where a refund happens after the cashback was already spent, and the customer's balance goes negative or is deducted from future earnings instead of being blocked
  - Questions:
    - Can a balance go negative, or do we absorb the loss?
    - On a partial refund that drops the purchase below the minimum, is all cashback reversed?
    - Is cashback restored if a cancelled order is reinstated?

- Rule: Should earn cashback only once per purchase
  - Example: The one where the same purchase notification arrives twice and cashback is credited once
  - Example: The one where a purchase split into two shipments still earns cashback once, on the order total
  - Counter-example: The one where a customer buys the same item twice in a row, and both are separate purchases that each earn cashback
  - Questions:
    - What uniquely identifies a purchase (order number, transaction ID, merchant and date)?
    - How long do we keep watching for duplicates?

- Rule: Should let cashback expire after a period of inactivity
  - Example: The one where a balance unused for 12 months expires
  - Example: The one where a customer is notified 30 days before their cashback expires
  - Counter-example: The one where a customer with no purchases for 11 months makes one purchase and the expiration clock resets for the whole balance
  - Questions:
    - Does each cashback amount expire on its own date, or does the whole balance share one date?
    - Does "activity" mean earning, spending, or simply logging in?
