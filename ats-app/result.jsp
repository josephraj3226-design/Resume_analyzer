<%@ page isELIgnored="false" %>
<html>
<head>
    <title>ATS Analysis Result</title>
    <style>
        body { font-family: sans-serif; padding: 30px; background: #f4f4f9; }
        .result-box { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); white-space: pre-wrap; }
        .btn { display: inline-block; padding: 10px 20px; background: #007bff; color: white; text-decoration: none; border-radius: 5px; margin-top: 20px; }
    </style>
</head>
<body>
    <h2>Analysis & Recommendations</h2>
    
    <div class="result-box">
        ${analysis}
    </div>

    <a href="analyze" class="btn">Download Improved Resume (PDF)</a>
    <a href="index.jsp" style="margin-left:15px;">Analyze Another</a>
</body>
</html>