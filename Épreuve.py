import os
from pathlib import Path
from urllib.parse import quote
from openpyxl import load_workbook

INPUT_EXCEL = "bulunanlar.xlsx"
OUTPUT_EXCEL = "bulunan_evler.xlsx"
LINK_COL = 8  # H sütunu


def main() -> None:
    if not os.path.exists(INPUT_EXCEL):
        print(f"Dosya bulunamadı: {INPUT_EXCEL}")
        return

    redirect_uri = (Path(__file__).resolve().parent / "redirect.html").as_uri()
    wb = load_workbook(INPUT_EXCEL)
    ws = wb["Listings"] if "Listings" in wb.sheetnames else wb.active

    updated = 0
    for row in range(2, ws.max_row + 1):
        cell = ws.cell(row, LINK_COL)
        raw_url = (
            cell.hyperlink.target
            if (cell.hyperlink and cell.hyperlink.target)
            else str(cell.value or "")
        ).strip()

        if raw_url.startswith("=HYPERLINK("):
            parts = raw_url.split('"')
            if len(parts) >= 2:
                raw_url = parts[1].strip()

        if not raw_url.startswith(("http://", "https://")):
            continue

        wrapped_url = f"{redirect_uri}?u={quote(raw_url, safe='')}"
        cell.value = "Open listing"
        cell.hyperlink = wrapped_url
        cell.style = "Hyperlink"
        updated += 1

    wb.save(OUTPUT_EXCEL)
    print(f"Hazır: {updated} link yönlendiriciye bağlandı -> {OUTPUT_EXCEL}")


if __name__ == "__main__":
    main()