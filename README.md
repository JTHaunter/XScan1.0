# Listing Lens

Listing Lens is a Java desktop app that screens eBay listing screenshots for common warning signs.

## Run

Requires a **JDK** (not just a Java runtime); JDK 21 LTS is recommended. To compile from a VS Code PowerShell terminal, `javac` must be on PATH:

```powershell
java -version
javac -version
```

If `javac` is not recognized, install a JDK such as [Eclipse Temurin 21](https://adoptium.net/temurin/releases/), enable the installer option to add Java to PATH, then restart VS Code. Installing Ollama does not install Java.

From the project folder:

```powershell
javac -d bin src\App.java
java -cp bin App
```

In VS Code, you can also run `App.java` from the Java editor.

## Local visual AI

The app's image review uses [Ollama](https://ollama.com/) running on your computer. It does not send screenshots to a hosted AI service.

1. Install Ollama for Windows and make sure its local service is running.
2. In a terminal, download a vision-capable model:

   ```powershell
   ollama pull qwen2.5vl:3b
   ```

3. Confirm the model is installed with `ollama list`. The app uses `qwen2.5vl:3b` by default; set `OLLAMA_MODEL` before launching if you want to use another Ollama vision model.
4. Start the app using the commands below, then add screenshots and select **Check listing**. The visual review appears in **AI visual review (local)**.

After checking, the **Listing summary** shows the detected product, seller, price, condition, seller feedback, description, price-research status, and visual review together. OCR and AI guesses should be checked against the screenshot.

If Ollama is installed but the app cannot connect, start its service from another terminal with `ollama serve`. The first image review can take longer while the model loads. A vision model uses memory and may run slowly on computers without a capable GPU.

The vision review describes visible condition clues and possible mismatch with the stated condition. It cannot confirm authenticity, detect hidden/internal defects, or prove that a listing is legitimate.

## Screenshot analysis

1. Select **Add screenshots** and choose one or more PNG, JPG, GIF, or BMP images.
2. The app uses local [Tesseract OCR](https://tesseract-ocr.github.io/) in the background to help detect text fields and listing warning signs. Install Tesseract and put `tesseract` on your PATH for OCR. No raw OCR text box is needed.
3. Paste the eBay listing URL and choose **Get listing details**. URL import requires the eBay API credentials described above. **Check listing** requires a successfully imported eBay URL.
4. Review the imported and OCR-detected fields, then choose **Check listing** to run the local Ollama image review and listing checks.

OCR and image review are performed locally. Listing information is retrieved from eBay only when you use the listing URL or price research.

## eBay price research

Paste an eBay listing URL and choose **Get listing details** to import the current title, seller name, price, condition, seller feedback, and available short description. This lookup requires an eBay developer application; set `EBAY_CLIENT_ID` and `EBAY_CLIENT_SECRET` in the environment used to launch the app. Optionally set `EBAY_MARKETPLACE_ID` (defaults to `EBAY_US`). Do not put credentials in source code or commit them. For example, set the variables in PowerShell before starting the app:

```powershell
$env:EBAY_CLIENT_ID = "your-app-client-id"
$env:EBAY_CLIENT_SECRET = "your-app-client-secret"
$env:EBAY_MARKETPLACE_ID = "EBAY_US"
java -cp bin App
```

When you check a listing, the app sends the editable product title to eBay's Browse API and looks up up to 50 active, fixed-price listings. It reports the median asking price of listings whose condition matches the entered condition. This is a rough comparison, not a sold-price history or a reliable valuation; titles can match different models or bundles. eBay API access must be enabled for your developer application.

## Assessment limits

The URL lookup reports the condition declared in eBay listing metadata. The rule-based screen checks for off-platform payment/contact requests, risky payment methods, suspicious links, urgency/deposit language, description/condition clues, seller feedback concerns, and a low listing price relative to the eBay comparable median. Neither the screen nor local visual AI can verify the seller or item, determine authenticity, or guarantee safety. Confirm details on eBay and pay only through eBay checkout and buyer protections.
