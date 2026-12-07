# Listing Lens

Listing Lens is a small Java desktop app for screening eBay listing screenshots for common scam warning signs.

## Run

Requires Java 8 or later. From the project folder:

```powershell
javac -d bin src\App.java
java -cp bin App
```

In VS Code, you can also run `App.java` from the Java editor.

## Use

1. Select **Add screenshots** and choose one or more PNG, JPG, GIF, or BMP images.
2. Listing Lens attempts local OCR with [Tesseract](https://tesseract-ocr.github.io/). Install Tesseract and make sure `tesseract` is on your PATH to enable automatic text extraction. Screenshots are not uploaded.
3. Check and edit the extracted text. If Tesseract is unavailable, paste the listing text manually.
4. Optionally enter the asking price, your estimate of the typical price, and seller feedback details, then select **Check listing**.

The result is a transparent, rule-based risk screen. It looks for off-platform payment/contact requests, risky payment methods, suspicious links, urgency/deposit language, unusually low prices compared with your estimate, and seller feedback concerns. It does not access eBay, verify the item or seller, or determine authenticity. Treat results as prompts for further checks, and use eBay checkout and buyer protections.
