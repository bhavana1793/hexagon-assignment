import json
import os
from pathlib import Path
import xml.etree.ElementTree as ET


REPORTS_DIR = Path("target") / "surefire-reports"
CATEGORY_DATA_PATH = Path("target") / "allure-category-distribution.json"
SUITES = (
    ("API_Tests", "API Tests"),
    ("UI_Tests", "UI Tests"),
)
CATEGORIES = (
    ("Positive UI tests", "#1a7f37"),
    ("Negative UI tests", "#cf222e"),
    ("Positive API tests", "#0969da"),
    ("Negative API tests", "#bf8700"),
)


def category_for(class_name, test_name):
    if class_name.startswith("api."):
        test_type = "API"
    elif class_name.startswith("ui.tests."):
        test_type = "UI"
    else:
        return None

    polarity = (
        "Negative"
        if "negative" in f"{class_name} {test_name}".lower()
        else "Positive"
    )
    return f"{polarity} {test_type} tests"


def main():
    summary = ["## Test results", ""]
    counts = {label: 0 for label, _ in CATEGORIES}

    for suffix, suite_name in SUITES:
        xml_report = REPORTS_DIR / f"TEST-TestSuite-{suffix}.xml"
        text_report = REPORTS_DIR / f"TestSuite-{suffix}.txt"

        summary.extend((f"### {suite_name}", ""))
        if not xml_report.is_file():
            summary.extend(("No Surefire report was generated.", ""))
            continue

        tree = ET.parse(xml_report)
        root = tree.getroot()
        root.set("name", suite_name)

        test_cases = root.findall(".//testcase")
        for test_case in test_cases:
            class_name = test_case.get("classname")
            suffix_marker = f"({suffix})"
            if class_name and class_name.endswith(suffix_marker):
                test_case.set("classname", class_name[:-len(suffix_marker)])

        named_xml_report = REPORTS_DIR / f"TEST-{suffix}.xml"
        tree.write(named_xml_report, encoding="utf-8", xml_declaration=True)
        xml_report.unlink()

        if text_report.is_file():
            text = text_report.read_text(encoding="utf-8")
            text = text.replace("Test set: TestSuite", f"Test set: {suite_name}")
            text = text.replace("in TestSuite", f"in {suite_name}")
            (REPORTS_DIR / f"{suffix}.txt").write_text(text, encoding="utf-8")
            text_report.unlink()

        failures = int(root.get("failures", "0")) + int(root.get("errors", "0"))
        summary.append(
            f"{root.get('tests', '0')} tests; {failures} failures; "
            f"{root.get('skipped', '0')} skipped."
        )
        summary.append("")

        for test_case in test_cases:
            class_name = test_case.get("classname", "")
            test_name = test_case.get("name", "unnamed test")
            category = category_for(class_name, test_name)
            if category:
                counts[category] += 1

            status = "passed"
            if test_case.find("failure") is not None:
                status = "failed"
            elif test_case.find("error") is not None:
                status = "error"
            elif test_case.find("skipped") is not None:
                status = "skipped"
            summary.append(f"- `{class_name}.{test_name}`: {status}")

        summary.append("")

    summary.extend(("### Test category distribution", ""))
    summary.extend(f"- {label}: {counts[label]}" for label, _ in CATEGORIES)
    summary.append("")
    CATEGORY_DATA_PATH.parent.mkdir(parents=True, exist_ok=True)
    CATEGORY_DATA_PATH.write_text(
        json.dumps(
            {
                "total": sum(counts.values()),
                "items": [
                    {"name": label, "count": counts[label], "color": color}
                    for label, color in CATEGORIES
                ],
            },
            indent=2,
        ),
        encoding="utf-8",
    )

    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with Path(summary_path).open("a", encoding="utf-8") as output:
            output.write("\n".join(summary))


if __name__ == "__main__":
    main()
