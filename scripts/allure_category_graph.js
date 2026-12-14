(function () {
  var svgNamespace = "http://www.w3.org/2000/svg";
  var widgetName = "test-category-distribution";

  function createSvgElement(tagName, attributes) {
    var element = document.createElementNS(svgNamespace, tagName);
    Object.keys(attributes).forEach(function (name) {
      element.setAttribute(name, attributes[name]);
    });
    return element;
  }

  function addText(parent, text, x, y, fontSize, fill) {
    var element = createSvgElement("text", {
      x: x,
      y: y,
      "font-family": "Arial, sans-serif",
      "font-size": fontSize,
      fill: fill || "#24292f",
    });
    element.textContent = text;
    parent.appendChild(element);
  }

  function CategoryDistributionWidgetView() {
    return allure.components.WidgetStatusView.extend({
      className: "test-category-distribution-widget",

      onBeforeRender: function () {
        this.template = function () {
          return (
            '<h2 class="widget__title">Test cases by category</h2>' +
            '<div class="test-category-distribution-widget__chart"></div>'
          );
        };
      },

      onRender: function () {
        var items = this.model.get("items") || [];
        var total = items.reduce(function (sum, item) {
          return sum + item.count;
        }, 0);
        var svg = createSvgElement("svg", {
          viewBox: "0 0 680 360",
          width: "100%",
          height: "360",
          role: "img",
          "aria-labelledby": "test-category-chart-title test-category-chart-description",
        });
        var title = createSvgElement("title", {
          id: "test-category-chart-title",
        });
        title.textContent = "Positive and negative API and UI test cases";
        svg.appendChild(title);

        var description = createSvgElement("desc", {
          id: "test-category-chart-description",
        });
        description.textContent = total + " test cases across four categories";
        svg.appendChild(description);

        var centerX = 160;
        var centerY = 175;
        var radius = 125;
        var angle = -Math.PI / 2;

        items.forEach(function (item) {
          if (item.count > 0 && total > 0) {
            var sweep = (item.count / total) * Math.PI * 2;
            if (item.count === total) {
              svg.appendChild(
                createSvgElement("circle", {
                  cx: centerX,
                  cy: centerY,
                  r: radius,
                  fill: item.color,
                  stroke: "#ffffff",
                  "stroke-width": "2",
                }),
              );
            } else {
              var endAngle = angle + sweep;
              var startX = centerX + radius * Math.cos(angle);
              var startY = centerY + radius * Math.sin(angle);
              var endX = centerX + radius * Math.cos(endAngle);
              var endY = centerY + radius * Math.sin(endAngle);
              var largeArc = sweep > Math.PI ? 1 : 0;
              svg.appendChild(
                createSvgElement("path", {
                  d:
                    "M " +
                    centerX +
                    " " +
                    centerY +
                    " L " +
                    startX.toFixed(2) +
                    " " +
                    startY.toFixed(2) +
                    " A " +
                    radius +
                    " " +
                    radius +
                    " 0 " +
                    largeArc +
                    " 1 " +
                    endX.toFixed(2) +
                    " " +
                    endY.toFixed(2) +
                    " Z",
                  fill: item.color,
                  stroke: "#ffffff",
                  "stroke-width": "2",
                }),
              );
              angle = endAngle;
            }
          }
        });

        items.forEach(function (item, index) {
          var y = 91 + index * 62;
          var percentage = total ? ((item.count / total) * 100).toFixed(1) : "0.0";
          svg.appendChild(
            createSvgElement("rect", {
              x: 340,
              y: y - 16,
              width: 18,
              height: 18,
              fill: item.color,
            }),
          );
          addText(svg, item.name, 370, y, 16);
          addText(
            svg,
            item.count + " tests (" + percentage + "%)",
            370,
            y + 22,
            13,
            "#57606a",
          );
        });

        addText(svg, "Total: " + total + " test cases", 78, 340, 14);
        this.el
          .querySelector(".test-category-distribution-widget__chart")
          .replaceChildren(svg);
      },
    });
  }

  allure.api.addWidget(
    "graph",
    widgetName,
    CategoryDistributionWidgetView(),
  );
})();
