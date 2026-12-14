# Retailer POS Testing in Pulse

After integrating the **TCB 8112 Basket Validation SDK**, use Pulse to verify the discount at your register. Run a basket in Pulse to get a printable test sheet with barcodes, quantities, prices, and expected totals. Scan the same basket at your register and compare the results.

**Before you begin**, sign in with a Pulse account that has Retailer POS Testing access. Connect your test register to the TCB test environment and choose products the register recognizes. If it doesn’t carry the items in a shared offer, start with [Test with products you sell](#test-with-products-you-sell).

[Open Retailer POS Testing in Pulse](https://pulse.thecouponbureau.org/coupon-clipper/offers?workflow=retailer#pos-home) · For a guided walkthrough, choose **Detailed walkthrough** or **Watch video guide** on the home screen.

## From Pulse to your test register

```mermaid
flowchart TD
    subgraph Pulse["In Pulse"]
        Offer["1. Choose a shared or custom offer"]
        Basket["2. Add products and select coupons"]
        Check["3. Check the discount and review the totals"]
        Offer --> Basket --> Check
    end
    Check --> Sheet["Download the POS test sheet"]
    subgraph Register["At your test register"]
        Scan["4. Scan products first, then coupons"]
        Match{"Do the applied coupons, subtotal,<br/>discount, and pre-tax total match Pulse?"}
        Scan --> Match
        Match -->|Yes| Pass["Test passed"]
        Match -->|No| Review["Check UPCs, quantities, prices,<br/>and coupon codes before retrying"]
    end
    Sheet --> Scan

    classDef handoff fill:#13596b,stroke:#13596b,color:#fff
    classDef success fill:#def4eb,stroke:#18705b,color:#104c40
    classDef retry fill:#fff4db,stroke:#ac7016,color:#65420d
    class Sheet handoff
    class Pass success
    class Review retry
```

If the results differ, [check the cause](#if-your-register-and-pulse-disagree). If you change the basket or coupons in Pulse, run **Check Discount** again and download a fresh sheet.

## Run your first test with a shared offer

![Pulse home showing the four testing steps and the Test shared offers button.](docs/retailer-pos/overview.jpg)

1. Select **Test shared offers** on the home screen and choose an offer. Select **Requirements** to see which products qualify, how many to buy, and what savings to expect.

   You can test in Pulse right away. For register setup, select **Download products for this offer** to get the eligible UPCs and prices, or download the full CSV from **Product Library** once for all shared offers.

   ![Purchase requirements for a shared offer showing the two-item minimum, $1 savings, product CSV download, and eligible UPCs.](docs/retailer-pos/requirements.jpg)

2. Select **Quick test** on an offer that provides it. Pulse prepares a qualifying basket, adds a test coupon, checks the discount, and opens checkout.
3. Review the applied coupon, subtotal, coupon discount, and amount to pay before tax. At checkout, open **PDFs → Test sheet PDF**. Print the sheet for the basket you just checked.

## Replay the basket at your register

1. Start a fresh transaction. Scan the **product barcodes** first. Match each item’s quantity and unit price to the sheet.
2. Scan the **coupon barcodes** in the order shown. If you chose a shared fetch code, scan it once. It can represent several coupons. If you need the individual fallback barcodes, use them in a separate checkout.
3. Before payment, compare the register result with Pulse. **The test passes when the same coupons apply and the subtotal, coupon discount, and pre-tax total match.**

**Check Discount** validates the basket without redeeming coupons. If you also test redemption, complete the test payment first, then redeem only the coupon codes returned as applied. See the [8112 checkout and redemption guide](8112-Redemption.md).

### A “buy two, save $1.00” example

Use one eligible product priced at $2.49 and one coupon. Run each row as a separate test with no other promotions.

| Basket at the register | Subtotal | Expected discount | Expected total before tax |
| --- | ---: | ---: | ---: |
| 2 eligible units at $2.49 each | $4.98 | $1.00 | $3.98 |
| 1 eligible unit at $2.49 | $2.49 | $0.00 | $2.49 |

The second basket checks the purchase requirement. With only one eligible item, the correct outcome is a zero discount.

## Test with products you sell

| On the Pulse home screen | What to do |
| --- | --- |
| **Product Library** | Find the UPCs used at your register. To add several products, choose **Upload products → Download CSV template**. Enter your UPCs, names, and unit prices, then upload the file. Keep the UPC column formatted as text to preserve leading zeros. |
| **Need a different offer?** | Choose a template and select **Use template**. Enter a description, eligible UPCs, the required quantity or spend, and the savings for that template. Review the values, then select **Create and lock offer**. |
| **My custom offers** | Select your saved offer. Choose **Review products** and add items in the quantities you want to test. Select **Add Coupon**, choose **Individual codes** or **Shared fetch code** when available, then select **Add coupons and go to checkout**. |
| **Import a basket** | If you already have a saved basket, upload or paste its JSON. Choose **Preview**, then **Load as new transaction** to open it in checkout. |

![The Create an offer form shows the description, required quantity, and UPC fields alongside My custom offers.](docs/retailer-pos/custom-offer.jpg)

At checkout, use **Product Library**, enter a UPC, or scan a product barcode to add another item. Under **Coupons and savings**, use **Add coupon** to enter or scan a code, or **Browse offers** to add another offer to the current transaction. Check the coupons you want to apply, run **Check Discount**, and download the updated test sheet.

## Test more scenarios

Open **Test Suite** on an offer card to explore the scenarios available for that offer. Choose a scenario, review its basket and expected outcome, then select **Run test**. Download the scenario’s PDF to repeat it at the register. **Prepare all PDFs** prepares sheets for the full set of scenarios for that offer.

When you finish a checkout, select **End transaction** and confirm to clear the basket and coupons before starting an independent test. You can revisit saved checks in **Transaction history**.

## If your register and Pulse disagree

| What you see | What to check first |
| --- | --- |
| The subtotals differ | Compare each UPC, quantity, and unit price with the sheet. Check whether a store or loyalty promotion changed the basket before 8112 validation. |
| The subtotals match, but a different coupon applies | Open **Requirements** for the offer. Compare the eligible UPCs and the complete coupon codes sent for validation, including scan order. Generate a fresh code and test sheet if a fetch code expired or was already used. |
| The SDK returns the expected discount, but the register total differs | Check how the POS applies `discount_in_cents`. A value of `100` means $1.00. Compare the totals before tax. For implementation details, see the [SDK integration guides](README.md#choose-the-right-guide). |
