# Basic Cashback Calculation — Example Mapping

**User story**

> As a customer
> I want to earn cashback on my purchases
> So that I'm rewarded for shopping with partner merchants

**Acceptance criteria (from the story)**

- Cashback is calculated as a percentage of the purchase amount
- Each merchant has a configured cashback rate
- Cashback is credited to the customer's rewards balance

**Decisions**

- The purchase amount we receive is already the eligible amount (net of discounts, taxes and shipping). We only apply the rate.
- All amounts are in one currency. Purchases have no currency field.
- Merchants and their rates are seeded at startup. Managing them through an API comes in a later story.
- A customer is known only by an ID that the purchase carries. No registration step is needed.
- Credited cashback can be used right away. There is no pending period in this feature.

---

- Rule: Must calculate cashback as the purchase amount multiplied by the merchant's rate, rounded down to the cent

  | Purchase amount | Merchant rate | Cashback earned | Why                                   |
  |-----------------|---------------|-----------------|---------------------------------------|
  | 200.00          | 2%            | 4.00            | Normal case, exact result             |
  | 59.90           | 5%            | 2.99            | 2.995 rounds down, never up           |
  | 100.00          | 2.5%          | 2.50            | Fractional rate                       |
  | 0.10            | 2%            | 0.00            | Boundary: result below one cent       |

- Rule: Must use the cashback rate configured for the merchant where the purchase was made

  | Merchant   | Configured rate | Purchase amount | Cashback earned |
  |------------|-----------------|-----------------|-----------------|
  | Merchant A | 2%              | 100.00          | 2.00            |
  | Merchant B | 10%             | 100.00          | 10.00           |
  | Merchant C | 0%              | 100.00          | 0.00            |

  - Counter-example: The one where a merchant raises its rate from 2% to 5% after a purchase, and the cashback already earned on that purchase stays at the 2% amount
  - Notes: A rate is between 0% and 100% inclusive, with at most two decimal places (e.g. 2.5%, 1.25%).

- Rule: Must reject a purchase at a merchant that is not a partner
  - Example: The one where a customer buys from a merchant with no configured rate, and the purchase is rejected as "merchant not found". Nothing is recorded and the balance is unchanged.

- Rule: Must reject a purchase whose amount is not a positive value in cents

  | Purchase amount | Outcome  | Why                                         |
  |-----------------|----------|---------------------------------------------|
  | 0.01            | Accepted | Boundary: smallest valid amount, earns 0.00 |
  | 0.00            | Rejected | Not positive                                |
  | -50.00          | Rejected | Not positive                                |
  | 10.005          | Rejected | More than two decimal places                |

- Rule: Must credit the earned cashback to the customer's rewards balance and record the credit

  | Balance before | Cashback earned | Balance after | Why                                      |
  |----------------|-----------------|---------------|------------------------------------------|
  | (none)         | 4.00            | 4.00          | First purchase opens the balance         |
  | 10.00          | 4.00            | 14.00         | Earnings accumulate                      |
  | 10.00          | 0.00            | 10.00         | Boundary: zero cashback leaves it as is  |

  - Example: The one where a purchase is credited, and a record keeps the purchase, the merchant, the rate used and the cashback earned
  - Counter-example: The one where two customers buy from the same merchant, and each purchase is credited only to its own customer's balance

- Rule: Must credit each purchase only once
  - Example: The one where the same purchase (same purchase ID) is submitted twice. The second submission returns the original result, and the balance goes up only once.
  - Counter-example: The one where a customer makes two separate purchases with the same amount at the same merchant (different purchase IDs), and each one earns cashback

---

## Out of scope for this feature (candidates for later stories)

- Managing merchants and rates through an API
- Program enrollment and eligibility of the customer
- Category-specific or promotional rates
- Excluded items and payment methods (gift cards, fees, paying with cashback)
- Minimum purchase amount
- Per-purchase and monthly caps
- Pending period before cashback becomes available
- Reversal on refund or cancellation
- Redeeming / spending the balance
- Multiple currencies
