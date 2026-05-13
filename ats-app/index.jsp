<!DOCTYPE html>
<html>
<head>
    <title>AI ATS Optimizer</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }
        textarea { width: 100%; height: 150px; margin-bottom: 20px; }
        input[type="text"] { width: 100%; padding: 10px; margin-bottom: 20px; }
        button { padding: 10px 20px; background: #2b5797; color: white; border: none; cursor: pointer; }
    </style>
</head>
<body>
    <h2>ATS Resume Analyzer</h2>
    <form action="analyze" method="POST">
        <label>Target Company:</label>
        <input type="text" name="company" required>
        
        <label>Job Description:</label>
        <textarea name="jd" required></textarea>
        
        <label>Paste Resume Content:</label>
        <textarea name="resume" required></textarea>
        
        <button type="submit">Analyze with Gemini</button>
    </form>
</body>
</html>