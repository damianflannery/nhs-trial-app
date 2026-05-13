<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Dashboard – NHS Clinical Trial</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/nhsuk/nhsuk.min.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/nhsuk/chart.css">
  <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
  <style>

  </style>
</head>
<body>
  <jsp:include page="/WEB-INF/templates/header.jsp"/>

  <div class="nhsuk-width-container">
    <main class="nhsuk-main-wrapper" id="main-content" role="main">
      <div class="nhsuk-grid-row">
        <div class="nhsuk-grid-column-full">

          <h1 class="nhsuk-heading-xl">Clinical Trial Dashboard</h1>

          <p class="nhsuk-body-l">
            Use this system to enrol participants into the clinical trial.
          </p>

          <div class="stats-row">
                          <div class="stat-card">
                              <p class="stat-card__label">Total Submissions</p>
                              <p class="stat-card__value">${totalSubmissions}</p>
                          </div>

                          <!-- ── Footer ── -->
                              <div class="page-footer">
                                  <a class="nhsuk-button nhsuk-button--secondary" href="${pageContext.request.contextPath}/person" data-testid="enrol-link">
                                      Enrol New Patient
                                  </a>
                              </div>
                      </div>



          <%-- Chart placeholder – replaced with chart code by the developer --%>
          <!-- ── Chart card ── -->
                      <div class="chart-card">
                          <h2 class="chart-card__title">Blood Pressure Plot</h2>

                          <!-- Controls -->
                          <div class="ctrl-bar">
                              <div class="ctrl-group">
                                  <span class="ctrl-label">Sex</span>
                                  <div class="seg seg-sex" id="seg-sex">
                                      <button class="active" data-val="both">Both</button>
                                      <button data-val="Male">Male</button>
                                      <button data-val="Female">Female</button>
                                  </div>
                              </div>
                              <div class="ctrl-group">
                                  <span class="ctrl-label">Treatment</span>
                                  <div class="seg seg-tx" id="seg-tx">
                                      <button class="active" data-val="both">Both</button>
                                      <button data-val="Drug">Drug</button>
                                      <button data-val="Placebo">Placebo</button>
                                  </div>
                              </div>
                              <div class="ctrl-group">
                                  <span class="ctrl-label">Age indicator</span>
                                  <div class="toggle-wrap">
                                      <div class="toggle-track on" id="age-toggle" onclick="toggleAge()">
                                          <div class="toggle-knob"></div>
                                      </div>
                                      <span class="toggle-text" id="age-toggle-text">On — size = age</span>
                                  </div>
                              </div>
                          </div>

                          <!-- Canvas -->
                          <div class="chart-canvas-wrap">
                              <canvas id="bpChart"
                                      role="img"
                                      aria-label="Scatter plot of systolic vs diastolic blood pressure. Color encodes sex, shape encodes treatment, size encodes age.">
                              </canvas>
                          </div>

                          <!-- Legend -->
                          <div class="legend-section">
                              <div class="legend-group">
                                  <div class="legend-lbl">Sex (color)</div>
                                  <div class="legend-row">
                                      <svg width="13" height="13"><circle cx="6.5" cy="6.5" r="6" fill="#005eb8"/></svg> Male
                                  </div>
                                  <div class="legend-row">
                                      <svg width="13" height="13"><circle cx="6.5" cy="6.5" r="6" fill="#d4537e"/></svg> Female
                                  </div>
                              </div>
                              <div class="legend-group">
                                  <div class="legend-lbl">Treatment (shape)</div>
                                  <div class="legend-row">
                                      <svg width="13" height="13"><circle cx="6.5" cy="6.5" r="6" fill="#768692"/></svg> Drug (circle)
                                  </div>
                                  <div class="legend-row">
                                      <svg width="13" height="13"><rect x="0.5" y="0.5" width="12" height="12" rx="2" fill="#768692"/></svg> Placebo (square)
                                  </div>
                              </div>
                              <div class="legend-group" id="age-legend" style="transition: opacity .2s;">
                                  <div class="legend-lbl">Age (size)</div>
                                  <div class="legend-row">
                                      <svg width="20" height="20"><circle cx="10" cy="10" r="4" fill="#768692"/></svg> Younger (20s–30s)
                                  </div>
                                  <div class="legend-row">
                                      <svg width="20" height="20"><circle cx="10" cy="10" r="7" fill="#768692"/></svg> Middle (40s–60s)
                                  </div>
                                  <div class="legend-row">
                                      <svg width="20" height="20"><circle cx="10" cy="10" r="9" fill="#768692"/></svg> Older (70s+)
                                  </div>
                              </div>
                          </div>
                      </div><!-- /.chart-card -->

        </div>
      </div>

    </main>
  </div>

  <script>
      // ── Data (injected by Spring/JSP) ─────────────────────────────
      const rawData = ${bpChartData};

      // ── State ──────────────────────────────────────────────────────
      let sexFilter = 'both';
      let txFilter  = 'both';
      let ageOn     = true;

      // ── Helpers ────────────────────────────────────────────────────
      function ageToRadius(age) {
          // Maps age 20–85 → radius 5–21px
          return 5 + ((age - 20) / 65) * 16;
      }

      // ── Chart ──────────────────────────────────────────────────────
      function buildChart() {
          const filtered = rawData.filter(d =>
              (sexFilter === 'both' || d.gender    === sexFilter) &&
              (txFilter  === 'both' || d.treatment === txFilter)
          );

          const data   = filtered.map(d => ({ x: d.x, y: d.y }));
          const colors = filtered.map(d => d.gender === 'Female' ? '#d4537ecc' : '#005eb8cc');
          const border = filtered.map(d => d.gender === 'Female' ? '#d4537e'   : '#005eb8');
          const shapes = filtered.map(d => d.treatment === 'Drug' ? 'circle' : 'rect');
          const radii  = filtered.map(d => ageOn ? ageToRadius(d.age) : 8);

          if (window._bpChart) window._bpChart.destroy();

          const ctx = document.getElementById('bpChart').getContext('2d');
          window._bpChart = new Chart(ctx, {
              type: 'scatter',
              data: {
                  datasets: [{
                      label: 'Patients',
                      data,
                      backgroundColor: colors,
                      borderColor:     border,
                      borderWidth:     1.5,
                      pointStyle:      shapes,
                      pointRadius:     radii,
                      pointHoverRadius: radii.map(r => r + 3),
                  }]
              },
              options: {
                  responsive:          true,
                  maintainAspectRatio: false,
                  layout: { padding: 8 },
                  scales: {
                      x: {
                          title: { display: true, text: 'Systolic (mmHg)', color: '#4c6272', font: { size: 12 } },
                          min: 90, max: 170,
                          grid:  { color: 'rgba(0,0,0,0.06)' },
                          ticks: { color: '#768692' }
                      },
                      y: {
                          title: { display: true, text: 'Diastolic (mmHg)', color: '#4c6272', font: { size: 12 } },
                          min: 45, max: 110,
                          grid:  { color: 'rgba(0,0,0,0.06)' },
                          ticks: { color: '#768692' }
                      }
                  },
                  plugins: {
                      legend: { display: false },
                      tooltip: {
                          backgroundColor: '#ffffff',
                          borderColor:     'rgba(0,0,0,0.12)',
                          borderWidth:     1,
                          titleColor:      '#212b32',
                          bodyColor:       '#4c6272',
                          padding:         12,
                          callbacks: {
                              title: ctx => {
                                  const d = filtered[ctx[0].dataIndex];
                                  return d.gender + ' · ' + d.treatment;
                              },
                              label: ctx => {
                                  const d = filtered[ctx.dataIndex];
                                  return [
                                      'Systolic:      ' + d.x + ' mmHg',
                                      'Diastolic:    ' + d.y + ' mmHg',
                                      'Age:             ' + d.age,
                                      'Side effects: ' + (d.sideEffects || 'None'),
                                  ];
                              }
                          }
                      }
                  }
              }
          });
      }

      // ── Segment controls ───────────────────────────────────────────
      function setSegment(groupId, val, setter) {
          document.querySelectorAll('#' + groupId + ' button').forEach(b => {
              b.classList.toggle('active', b.dataset.val === val);
          });
          setter(val);
          buildChart();
      }

      document.querySelectorAll('#seg-sex button').forEach(b =>
          b.addEventListener('click', () => setSegment('seg-sex', b.dataset.val, v => sexFilter = v))
      );
      document.querySelectorAll('#seg-tx button').forEach(b =>
          b.addEventListener('click', () => setSegment('seg-tx', b.dataset.val, v => txFilter = v))
      );

      // ── Age toggle ─────────────────────────────────────────────────
      function toggleAge() {
          ageOn = !ageOn;
          document.getElementById('age-toggle').classList.toggle('on', ageOn);
          document.getElementById('age-toggle-text').textContent = ageOn ? 'On — size = age' : 'Off — uniform size';
          document.getElementById('age-legend').style.opacity = ageOn ? '1' : '0.3';
          buildChart();
      }

      // ── Init ───────────────────────────────────────────────────────
      buildChart();
  </script>

  <jsp:include page="/WEB-INF/templates/footer.jsp"/>
  <script src="${pageContext.request.contextPath}/nhsuk/nhsuk.min.js" defer></script>
</body>
</html>
