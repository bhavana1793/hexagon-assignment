import shutil
from pathlib import Path


REPORT_DIR = Path("target") / "site" / "allure-maven-plugin"
CATEGORY_DATA = Path("target") / "allure-category-distribution.json"
GRAPH_SCRIPT = Path("scripts") / "allure_category_graph.js"
GRAPH_NAME = "test-category-distribution"


def main():
    index_path = REPORT_DIR / "index.html"
    widget_data_path = REPORT_DIR / "widgets" / f"{GRAPH_NAME}.json"
    graph_script_path = REPORT_DIR / f"{GRAPH_NAME}.js"

    if not index_path.is_file():
        raise FileNotFoundError(f"Allure report index was not generated: {index_path}")
    if not CATEGORY_DATA.is_file():
        raise FileNotFoundError(f"Category data was not generated: {CATEGORY_DATA}")
    if not GRAPH_SCRIPT.is_file():
        raise FileNotFoundError(f"Allure graph plugin is missing: {GRAPH_SCRIPT}")

    widget_data_path.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(CATEGORY_DATA, widget_data_path)
    shutil.copyfile(GRAPH_SCRIPT, graph_script_path)

    script_tag = f'<script src="{GRAPH_NAME}.js"></script>'
    report_html = index_path.read_text(encoding="utf-8")
    if script_tag not in report_html:
        closing_body = "</body>"
        if closing_body not in report_html:
            raise ValueError(f"Allure report has no {closing_body} tag: {index_path}")
        report_html = report_html.replace(
            closing_body,
            f"    {script_tag}\n{closing_body}",
            1,
        )
        index_path.write_text(report_html, encoding="utf-8")


if __name__ == "__main__":
    main()
