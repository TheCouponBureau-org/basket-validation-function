# Retailer POS Testing in Pulse

Simulate a sale in Pulse, then repeat it at your test register. Compare the coupons and totals to spot and fix issues before going live.

[Open Retailer POS Testing in Pulse](https://pulse.thecouponbureau.org/coupon-clipper/offers?workflow=retailer#pos-home) and sign in. Choose **Start with shared offers** to try sample products, or [use your own products](#test-with-products-you-sell). For a guided example, select **Video guide** on Home.

![Pulse Home with shared offers, your own offers, Past results and the Video guide](docs/retailer-pos/overview.jpg)

## From Pulse to your test register

```mermaid
flowchart TD
    subgraph Pulse["In Pulse"]
        Shared["Choose a shared offer"] --> Basket["Review products and add items"]
        Custom["Create or select a custom offer"] --> Basket
        Basket --> Checkout["Go to checkout and select coupons"]
        Checkout --> Check["Check discount"]
        Check -->|Changed products or coupons| Recheck["Check discount again"]
    end

    Check --> Sheet["Download POS test sheet"]
    Recheck --> Sheet

    subgraph Register["At your test register"]
        Scan["Scan products first, then coupons"]
        Scan --> Match{"Do the applied coupons, subtotal,<br/>discount and total before tax<br/>match the sheet?"}
        Match -->|Yes| Pass["Test passed"]
        Match -->|No| Fix["Check products, prices, quantities<br/>and coupon codes"]
        Fix -->|Correct the sale and retry| Scan
    end

    Sheet --> Scan
    style Sheet fill:#13596b,stroke:#13596b,color:#fff
    style Pass fill:#def4eb,stroke:#18705b,color:#104c40
    style Fix fill:#fff4db,stroke:#ac7016,color:#65420d
```

If the results differ, [check what to fix](#if-your-register-and-pulse-disagree). If you change anything in Pulse, check the discount again and download a new sheet before retrying.

## Run your first test with a shared offer

1. On Home, select **Start with shared offers**. Find **Buy 2 Products in Group A and Save $1.00**.
2. Open **Requirements** on the offer card. Group A is the list of products that count toward this offer. Check the product name, size and barcode number (UPC).

   ![Purchase requirements showing the two-item minimum, $1 savings and eligible products](docs/retailer-pos/requirements.jpg)

3. Close **Requirements**, check the box on the offer and select **Review products**.
4. Select **Add** beside the first dish soap. Use **+** to set the quantity to **2**.
5. If you see **Next**, select it and choose **Individual codes**. Select **Go to checkout**. Pulse adds the coupon for your offer.

**Shortcut** — When available, **Quick test** builds a sample basket and checks the discount for you.

## Check the discount

Check the unit price and quantity in **Your basket**. The amount beside each product is its line total. Two bottles at $2.49 each give you a **$4.98 subtotal**.

![Checkout with two bottles, quantity controls and the selected coupon](docs/retailer-pos/basket.jpg)

### Change the sale if needed

- **Change quantities.** Use **+** or **−**, or type a number. Select **Remove** to take a product out. For this offer, reducing the quantity to one shows **Add 1 more item to qualify**. Set it back to two for this test.
- **Choose other qualifying products.** Select **View offer products** beside **Your basket**. Adjust the items under each offer. **Update basket** keeps your coupons. **Cancel** leaves the sale unchanged.
- **Add other products.** Search or scan a barcode. Open **More ways to add products** for the camera or Product Library.
- **Change coupons.** Uncheck a coupon to leave it out. Select **Add coupon** to enter or scan a code, or **Add offer** to choose another offer.

![View offer products showing items already in the basket and the Update basket button](docs/retailer-pos/offer-products.jpg)

### Check your savings

Select **Check discount** to confirm which coupons applied. Pulse shows progress for simple quantity offers. For other rules, use **Requirements** on the offer card.

In this example, one coupon saves **$1.00**. The total before tax is **$3.98**.

![Checkout showing the subtotal, $1 savings, one applied coupon and $3.98 total before tax](docs/retailer-pos/checkout.jpg)

Select **Download POS test sheet**. If you edit the basket or change coupons, the previous result clears. Select **Check discount again** and download a fresh sheet.

> **Testing at your register?** Checking the discount leaves coupons available to scan. Skip **Test redemption in Pulse** because redeeming a coupon uses it.

## Replay the basket at your register

**One-time setup** — Connect your test register to the TCB test environment. For shared offers, use the **Shared products CSV** link on the test sheet to load the products and prices. Skip this step if they’re already set up.

1. Print the sheet and start a new sale at your test register.
2. Scan the product barcodes first. For this example, scan the dish soap twice. Confirm the quantity and unit price.
3. Scan the coupon barcodes in the order shown. If you chose **Shared code**, scan it once. Use the individual codes only in a separate sale.
4. Before payment, compare the applied coupons, subtotal, discount and total before tax with the sheet. **The test passes when all four match.**

## Test with products you sell

On Home, select **Start with your own offer**. If the offer is already in **My custom offers**, select it and go straight to **Review products**. Use **Edit** to change an existing offer.

To create an offer, follow these steps.

1. **Add your products if needed.** Select **Upload your products** to add UPCs, names and prices to the Product Library using the CSV template. You can also enter a new product’s name and price while creating the offer.
2. Select **Create offer** and choose a template that matches your offer.
3. Enter a description, the eligible 12-digit UPCs and the purchase rules. Separate UPCs with commas. If Pulse flags a code, check all 12 digits against the barcode, including any leading zero.
4. Set the savings. For “Buy 2, save $1,” enter **2** for the minimum quantity and **100** for the discount in cents.

   ![Create offer form with product codes, a minimum quantity of two and a $1 discount](docs/retailer-pos/custom-offer.jpg)

5. Select **Create and lock offer**. In **My custom offers**, select the saved offer, choose **Review products** and add the items. Continue to checkout.
6. [Check the discount](#check-the-discount) and download the test sheet. Make sure your products and prices are set up on the test register, then [repeat the sale](#replay-the-basket-at-your-register).

## Test more scenarios

Open **More tests** on an offer card. Choose a test, review **What to expect** and select **Run test**. For the same buy-two offer, try both baskets.

| Basket | Subtotal | Expected discount | Total before tax |
| --- | ---: | ---: | ---: |
| 1 bottle | $2.49 | $0.00 | $2.49 |
| 2 bottles | $4.98 | $1.00 | $3.98 |

![More tests showing one bottle when two are required, so no discount is expected](docs/retailer-pos/more-tests.jpg)

A zero discount is correct for one bottle. If you change the basket, Pulse updates the expected result when it recognizes the test. **Needs review** means you should compare the result with the offer rules yourself. **Reset to original** restores the starting basket.

**Create test sheets** uses the original scenarios. To include **Multiple coupons**, choose that test and select an **Additional offer** first. Otherwise, Pulse skips it and shows how many sheets are ready.

## Resume checkout or review past results

- **Resume checkout** appears on Home only when a sale is in progress.
- **Past results** on Home lets you reopen a saved check and download its test sheet.
- To try a variation in a new tab, select **More actions → Copy sale**.
- To start over, select **More actions → End sale** at checkout. This clears the basket and coupons. Past results stay saved.
- If you already have a basket in JSON format, use **More actions → Import basket JSON** at checkout.

## If your register and Pulse disagree

| What you see | What to check first |
| --- | --- |
| The subtotals differ | Compare UPCs, quantities and unit prices with the sheet. Check for store or loyalty discounts. |
| A different coupon applies, or none applies | Open **Requirements**. Check eligible products, minimum quantity or spend, and the coupon scan order. Compare the codes with the latest sheet. |
| A coupon was redeemed in Pulse | Open the sale and choose **Undo redemption** if available. Otherwise, get a new coupon. Check the discount again and download a fresh sheet. |
| A shared code expired | Generate a new code and download an updated sheet before retrying. |
| The discount matches but the total differs | Compare totals before tax. Ask your POS team to check that the discount was applied once and converted from cents to dollars. |

## Integrate the TCB SDK into your live POS

When the test results match, share the [TCB Basket Validation SDK integration guides](README.md#choose-the-right-guide) with your POS team. Follow the [checkout and redemption guide](8112-Redemption.md) to validate coupons before payment and redeem only the applied coupons after payment succeeds.
