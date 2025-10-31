const API_URL = "http://localhost:8080/posts";
let sentimentChart; // global reference for updating the chart later

// === Load Chart.js dynamically ===
const chartScript = document.createElement("script");
chartScript.src = "https://cdn.jsdelivr.net/npm/chart.js";
document.head.appendChild(chartScript);

// === Fetch & display analytics summary ===
async function loadAnalytics() {
  try {
    const res = await fetch("http://localhost:8080/analytics/summary");
    if (!res.ok) throw new Error("Failed to load analytics");
    const data = await res.json();

    document.getElementById("totalPosts").textContent = data.totalPosts;
    document.getElementById("totalLikes").textContent = data.totalLikes;
    document.getElementById("totalShares").textContent = data.totalShares;
    document.getElementById("avgLikes").textContent = data.averageLikesPerPost.toFixed(2);
    document.getElementById("avgShares").textContent = data.averageSharesPerPost.toFixed(2);

    const platformList = document.getElementById("platformList");
    platformList.innerHTML = "";
    Object.entries(data.postsPerPlatform).forEach(([platform, count]) => {
      const li = document.createElement("li");
      li.textContent = `${platform}: ${count} posts`;
      platformList.appendChild(li);
    });
  } catch (err) {
    console.error("Error loading analytics:", err);
  }
}

// === Reddit Topic Search ===
document.getElementById("searchForm").addEventListener("submit", async (e) => {
  e.preventDefault();

  const topic = document.getElementById("searchTopic").value.trim();
  if (!topic) return alert("Please enter a topic!");

  try {
    const res = await fetch(`http://localhost:8080/analytics/reddit/${topic}`);
    if (!res.ok) throw new Error("Failed to fetch Reddit posts");

    const posts = await res.json();
    const container = document.getElementById("postsContainer");
    container.innerHTML = `<h3>Results for "${topic}"</h3>`;

    if (posts.length === 0) {
      container.innerHTML += "<p>No posts found.</p>";
      updateSentimentChart({ positive: 0, negative: 0, neutral: 0 });
      return;
    }

    // --- Display Reddit posts ---
    let totalLikes = 0, totalShares = 0;
    let sentimentCounts = { positive: 0, negative: 0, neutral: 0 };

    posts.forEach((post) => {
      totalLikes += post.likes;
      totalShares += post.shares;

      const sentiment = (post.sentiment || "neutral").toLowerCase();
      if (sentimentCounts[sentiment] !== undefined) {
        sentimentCounts[sentiment]++;
      }

      const div = document.createElement("div");
      div.className = "post-card";
      div.innerHTML = `
        <h4>@${post.username}</h4>
        <p class="content">${post.content}</p>
        <p class="platform">📱 ${post.platform}</p>
        <p class="stats">👍 ${post.likes} | 🔁 ${post.shares}</p>
        <p>🧠 Sentiment: <span class="sentiment ${sentiment}">${post.sentiment || "Neutral"}</span></p>
      `;
      container.appendChild(div);
    });

    // --- Update the Analytics Summary Section ---
    const totalPosts = posts.length;
    const avgLikes = (totalLikes / totalPosts).toFixed(2);
    const avgShares = (totalShares / totalPosts).toFixed(2);

    document.getElementById("totalPosts").textContent = totalPosts;
    document.getElementById("totalLikes").textContent = totalLikes;
    document.getElementById("totalShares").textContent = totalShares;
    document.getElementById("avgLikes").textContent = avgLikes;
    document.getElementById("avgShares").textContent = avgShares;

    const platformList = document.getElementById("platformList");
    platformList.innerHTML = `<li>Reddit: ${totalPosts} posts</li>`;

    // --- Update Sentiment Pie Chart ---
    updateSentimentChart(sentimentCounts);

  } catch (err) {
    console.error("Error fetching Reddit data:", err);
    alert("❌ Error fetching Reddit data!");
  }
});

// === Create or Update Sentiment Pie Chart ===
function updateSentimentChart(sentimentCounts) {
  const ctx = document.getElementById("sentimentPieChart");
  if (!ctx) return;

  const data = {
    labels: ["Positive", "Negative", "Neutral"],
    datasets: [{
      data: [
        sentimentCounts.positive || 0,
        sentimentCounts.negative || 0,
        sentimentCounts.neutral || 0
      ],
      backgroundColor: ["#28a745", "#dc3545", "#ffc107"],
      borderWidth: 1
    }]
  };

  if (sentimentChart) {
    sentimentChart.data = data;
    sentimentChart.update();
  } else {
    sentimentChart = new Chart(ctx, {
      type: "pie",
      data,
      options: {
        responsive: true,
        plugins: {
          legend: { position: "bottom" },
          title: { display: true, text: "Sentiment Distribution" }
        }
      }
    });
  }
}

loadAnalytics();
