import json
import math
import os
from pathlib import Path
import time
import uuid
import xml.etree.ElementTree as ET


REPORTS_DIR = Path("target") / "surefire-reports"
ALLURE_RESULTS_DIR = Path("target") / "allure-results"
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


def create_pie_chart_svg(counts):
    total = sum(counts.values())
    if total == 0:
        return None

    center_x, center_y, radius = 190, 210, 135
    parts = [
        '<svg xmlns="http://www.w3.org/2000/svg" width="800" height="420" '
        'viewBox="0 0 800 420">',
        '<rect width="100%" height="100%" fill="#ffffff"/>',
        '<text x="400" y="38" text-anchor="middle" font-size="22" '
        'font-family="Arial, sans-serif" font-weight="bold">'
        "Test cases by category</text>",
    ]

    start_angle = -90.0
    for label, color in CATEGORIES:
        count = counts[label]
        if count == 0:
            continue

        sweep = 360 * count / total
        if count == total:
            parts.append(
                f'<circle cx="{center_x}" cy="{center_y}" r="{radius}" '
                f'fill="{color}"/>'
            )
        else:
            end_angle = start_angle + sweep
            start_x = center_x + radius * math.cos(math.radians(start_angle))
            start_y = center_y + radius * math.sin(math.radians(start_angle))
            end_x = center_x + radius * math.cos(math.radians(end_angle))
            end_y = center_y + radius * math.sin(math.radians(end_angle))
            large_arc = 1 if sweep > 180 else 0
            parts.append(
                f'<path d="M {center_x} {center_y} L {start_x:.2f} {start_y:.2f} '
                f'A {radius} {radius} 0 {large_arc} 1 {end_x:.2f} {end_y:.2f} Z" '
                f'fill="{color}"/>'
            )
        start_angle += sweep

    for index, (label, color) in enumerate(CATEGORIES):
        y = 112 + index * 64
        count = counts[label]
        percentage = count * 100 / total
        parts.extend(
            (
                f'<rect x="390" y="{y - 16}" width="20" height="20" fill="{color}"/>',
                f'<text x="424" y="{y}" font-size="17" '
                f'font-family="Arial, sans-serif">{label}</text>',
                f'<text x="424" y="{y + 24}" font-size="14" fill="#57606a" '
                f'font-family="Arial, sans-serif">{count} tests ({percentage:.1f}%)</text>',
            )
        )

    parts.append(
        f'<text x="190" y="390" text-anchor="middle" font-size="15" '
        f'font-family="Arial, sans-serif">Total: {total} test cases</text>'
    )
    parts.append("</svg>")
    return "\n".join(parts)


def add_allure_pie_chart(counts):
    svg = create_pie_chart_svg(counts)
    if svg is None:
        return

    result_id = str(
        uuid.uuid5(uuid.NAMESPACE_URL, "hexagon-assignment:test-category-distribution")
    )
    attachment_id = str(
        uuid.uuid5(uuid.NAMESPACE_URL, "hexagon-assignment:test-category-distribution-svg")
    )
    attachment_name = f"{attachment_id}-attachment.svg"
    ALLURE_RESULTS_DIR.mkdir(parents=True, exist_ok=True)
    (ALLURE_RESULTS_DIR / attachment_name).write_text(svg, encoding="utf-8")

    timestamp = int(time.time() * 1000)
    result = {
        "uuid": result_id,
        "historyId": result_id,
        "testCaseId": result_id,
        "fullName": "reporting.TestCategoryDistribution.pieChart",
        "name": "Test category distribution (report only)",
        "status": "passed",
        "stage": "finished",
        "start": timestamp,
        "stop": timestamp,
        "description": (
            "Report-only visualization of reported test cases by positive/negative "
            "and API/UI category. This entry is not an executed test."
        ),
        "labels": [
            {"name": "parentSuite", "value": "Test reporting"},
            {"name": "suite", "value": "Test category distribution"},
            {"name": "package", "value": "reporting"},
            {"name": "testClass", "value": "reporting.TestCategoryDistribution"},
            {"name": "testMethod", "value": "pieChart"},
            {"name": "tag", "value": "report-only"},
        ],
        "attachments": [
            {
                "name": "Test cases by category",
                "source": attachment_name,
                "type": "image/svg+xml",
            }
        ],
    }
    (ALLURE_RESULTS_DIR / f"{result_id}-result.json").write_text(
        json.dumps(result, indent=2),
        encoding="utf-8",
    )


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
    add_allure_pie_chart(counts)

    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with Path(summary_path).open("a", encoding="utf-8") as output:
            output.write("\n".join(summary))


if __name__ == "__main__":
    main()
