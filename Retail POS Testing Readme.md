# Retailer POS Testing in Pulse

Will a shopper get the right discount? Try a transaction in Pulse, then scan the same products and coupons at your test register. You can start in Pulse with sample products before your register is ready.

[**Open Retailer POS Testing in Pulse**](https://pulse.thecouponbureau.org/coupon-clipper/offers?workflow=retailer#pos-home) and sign in. To follow along on video, select **Video guide** on Home.

<details>
<summary>Video chapters (5 min 47 sec)</summary>

| Time | Topic |
| --- | --- |
| 0:00 | Introduction |
| 0:19 | Choose a shared offer |
| 0:47 | Build the basket |
| 1:07 | Check the discount |
| 1:28 | Download the POS test sheet and test at the register |
| 2:20 | Explore other checkout options |
| 3:53 | Create a custom offer |
| 4:44 | Test your custom offer |
| 5:15 | Resume checkout and review past results |
| 5:33 | Get started with the TCB SDK |

</details>

[Try a shared offer](#run-your-first-test-with-a-shared-offer) · [Use your own products](#test-with-products-you-sell) · [Troubleshoot a mismatch](#if-your-register-and-pulse-disagree)

![Pulse Home with shared offers, custom offers, Past results and the video guide](docs/retailer-pos/overview.jpg)

## From Pulse to your test register

```mermaid
flowchart TD
    A["Choose a shared or custom offer"] --> B["Add products and check the selected coupons"]
    B --> C["Check the discount in Pulse"]
    C --> D["Download the POS test sheet"]
    D --> E["Set up products and prices at the test register if needed"]
    E --> F["Scan products first, then coupons"]
    F --> G{"Do the applied coupons and totals match the sheet?"}
    G -->|Yes| H["Test passed"]
    G -->|No| I["Check barcodes, quantities, prices and coupon order"]
    I --> F
    style D fill:#13596b,stroke:#13596b,color:#fff
    style H fill:#def4eb,stroke:#18705b,color:#104c40
```

## Run your first test with a shared offer

1. On Home, select **Start with shared offers**. Find **Buy 2 Products in Group A and Save $1.00**.
2. Open **Requirements** on the offer card. Group A is the list of products that count toward this offer. Check the product name, size and barcode number (UPC).

   ![Purchase requirements showing the two-item minimum, $1 savings and eligible products](docs/retailer-pos/requirements.jpg)

3. Close **Requirements**, check the box on the offer and select **Add products to basket**.
4. Select **Add** beside the $2.49 dish soap. Use **+** to set the quantity to **2**.
5. If you see **Next**, select it and choose **Individual coupon barcodes**. Select **Go to checkout**. Pulse adds the coupon for your offer.

## Check the discount

1. In **Your basket**, confirm you have **2 bottles at $2.49 each**. Check that the coupon is selected under **Coupons**.

   ![Checkout before validation with two eligible bottles and one selected coupon](docs/retailer-pos/basket.jpg)

2. Select **Check discount**. Under **Applied coupons**, confirm which coupon gave the shopper the discount.
3. Select **Download POS test sheet**. Use this sheet to repeat the transaction at your register.

| What to compare | Expected result |
| --- | ---: |
| Applied coupons | 1 coupon for buying two bottles |
| Subtotal | $4.98 |
| Coupon discount | $1.00 |
| Total before tax | **$3.98** |

![Checkout result with the applied coupon, $1 discount and Download POS test sheet button](docs/retailer-pos/checkout.jpg)

> **Keep the coupon available for your register.** Skip **Test redemption in Pulse**. Checking the discount leaves the coupon available, but redeeming it uses it.

## Replay the basket at your register

Use a test register connected to the TCB test environment. If the products and prices are already set up, go straight to scanning.

- **Shared offers** — Use the **Shared products CSV** link on the POS test sheet to load the sample products and prices once.
- **Custom offers** — Confirm your register has the same product barcodes and prices as the sheet.

1. Print the sheet and start a new transaction at the test register.
2. Scan the dish soap barcode twice. Confirm the quantity is **2** and the unit price is **$2.49**.
3. Scan the coupon barcode once.
4. Before payment, compare the applied coupons, subtotal, discount and total before tax with the sheet. **The test passes when all four match.** If anything differs, [check what to fix](#if-your-register-and-pulse-disagree).

## Other checkout options

To try a variation without changing your original transaction, select **More actions → Copy Transaction**. The copy opens in a new tab.

| What you want to do | How to do it |
| --- | --- |
| Change a product | Edit the unit price or quantity, or select **Remove**. |
| Choose other eligible products | Select **Add more products to basket** beside **Your basket**. Adjust quantities and select **Update basket** to keep your coupons. **Cancel** discards your changes. |
| Add a different product | Search or scan a barcode. Open **More ways to add products** for the camera or Product Library. |
| Test without a coupon | Uncheck it under **Coupons**. |
| Use a coupon code or barcode you already have | Select **Enter or Scan Coupons**. |
| Choose another offer and its products from Pulse | Select **Browse Offers & Products**. |

![Add more products to basket with quantities for two products and the Update basket button](docs/retailer-pos/offer-products.jpg)

After any change, select **Check discount again** and download a fresh sheet. For this offer, reducing the quantity to one should remove the $1 discount.

### Scan several coupons

Select the offers before building your basket. When Pulse asks how you will scan, choose one method for the transaction.

- **Individual coupon barcodes** — Scan each coupon separately in the order shown on the sheet.
- **Bundled coupon barcodes** — Scan each bundle once for up to 15 eligible digital coupons. Skip the individual barcodes for those coupons.

## Test with products you sell

On Home, select **Start with your own offer**. If the offer is already in **My custom offers**, select it and go straight to **Add products to basket**. Use **Edit** to change an existing offer.

To create an offer, follow these steps.

1. **Add your products if needed.** Select **Upload your products** to add UPCs, names and prices to the Product Library using the CSV template. Keep UPCs as text to preserve leading zeros. Blank name, price or image cells keep existing details. You can also enter a new product’s name and price while creating the offer.
2. Select **Create offer** and choose a template that matches your offer.
3. Enter a description, the eligible 12-digit UPCs and the purchase rules. Separate UPCs with commas. If Pulse flags a code, check all 12 digits against the barcode, including any leading zero.
4. Set the savings. For “Buy 2, save $1,” enter **2** for the minimum quantity and **100** for the discount in cents.

   ![Create offer form with product codes, a minimum quantity of two and a $1 discount](docs/retailer-pos/custom-offer.jpg)

5. Select **Create and lock offer**. In **My custom offers**, select the saved offer, choose **Add products to basket** and add the items. Continue to checkout.
6. [Check the discount](#check-the-discount) and download the test sheet. Make sure your products and prices are set up on the test register, then [repeat the transaction](#replay-the-basket-at-your-register).

## Test more scenarios

For a quick check, choose **Run sample test** on an offer card. Pulse builds a sample basket and checks the discount automatically.

To try different baskets, open **Test scenarios**. Choose a test, review **What to expect** and select **Run test**. Try both baskets using the $2.49 dish soap from the walkthrough.

| Basket | Subtotal | Expected discount | Total before tax |
| --- | ---: | ---: | ---: |
| 1 bottle | $2.49 | $0.00 | $2.49 |
| 2 bottles | $4.98 | $1.00 | $3.98 |

The sample below uses a different dish soap priced at $2.89. The same two-item minimum applies.

![Test scenarios showing one item when two are required, so no discount is expected](docs/retailer-pos/more-tests.jpg)

**Pass** means the actual result matches the expected result. A zero discount is correct for one bottle. If the test fails, compare the products, quantities and applied coupons with **Requirements**. If you change the basket, Pulse updates the expected result when it recognizes the test. **Needs review** means you should compare the result with the offer rules yourself. **Reset to original** restores the starting basket.

**Create test sheets** uses the original scenarios. To include **Multiple coupons**, choose that test and select an **Additional offer** first. Otherwise, Pulse skips it and shows how many sheets are ready.

## Resume checkout or review past results

- **Resume checkout** appears on Home only when a transaction is in progress.
- **Past results** on Home lets you reopen a saved check and download its test sheet.
- To start over, select **More actions → End Transaction** at checkout. This clears the basket and coupons. Past results stay saved.
- **More actions → Import basket JSON** appears only when checkout has no products or coupons. Use it if you already have a transaction in JSON format. Hover over the information icon for instructions.

## If your register and Pulse disagree

| What you see | What to check first |
| --- | --- |
| The subtotals differ | Compare UPCs, quantities and unit prices with the sheet. Check for store or loyalty discounts. |
| A different coupon applies, or none applies | Open **Requirements**. Check eligible products, minimum quantity or spend, and the coupon scan order. Compare the codes with the latest sheet. |
| A coupon was redeemed in Pulse | Open the transaction and choose **Undo redemption** if available. Otherwise, get a new coupon. Check the discount again and download a fresh sheet. |
| A bundled coupon barcode expired | Generate a new code and download an updated sheet before retrying. |
| The discount matches but the total differs | Compare totals before tax. Ask your POS team to check that the discount was applied once and converted from cents to dollars. |

## Before you go live

Complete these checks with your POS team in the test environment before enabling Universal Coupons in production.

### Coupon validation

- [ ] Confirm that eligible products qualify and ineligible products do not.
- [ ] Test baskets just below and exactly at the minimum quantity and spending requirements.
- [ ] Test individual and bundled coupon barcodes in separate transactions.
- [ ] Test multiple coupons in one transaction.
- [ ] Change products or quantities and confirm the discount recalculates correctly.

### Transaction processing

- [ ] Confirm that the POS redeems only applied coupons after payment succeeds.
- [ ] Cancel a transaction before payment and confirm no coupons are redeemed. Then void a redeemed test transaction and verify the rollback.
- [ ] Simulate a network failure and verify that retrying does not redeem a coupon twice.

### Register verification

- [ ] Confirm that the same coupons apply in Pulse and at the test register.
- [ ] Match the register subtotal, discount and total before tax to the POS test sheet.
- [ ] Resolve any discrepancies and repeat the affected tests.

## Integrate the TCB SDK into your live POS

When the test results match, share the [TCB Basket Validation SDK integration guides](README.md#choose-the-right-guide) with your POS team. Follow the [checkout and redemption guide](8112-Redemption.md) to validate coupons before payment and redeem only the applied coupons after payment succeeds.
