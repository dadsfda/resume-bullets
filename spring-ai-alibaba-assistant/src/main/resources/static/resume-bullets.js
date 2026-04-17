const elements = {
	readmeModeTab: document.getElementById("readmeModeTab"),
	resumeModeTab: document.getElementById("resumeModeTab"),
	readmeModePanel: document.getElementById("readmeModePanel"),
	resumeModePanel: document.getElementById("resumeModePanel"),
	fileInput: document.getElementById("readmeFile"),
	fileMeta: document.getElementById("fileMeta"),
	resumeFileInput: document.getElementById("resumeFile"),
	resumeFileMeta: document.getElementById("resumeFileMeta"),
	resumeText: document.getElementById("resumeText"),
	extractProjectsButton: document.getElementById("extractProjectsButton"),
	extractStatusText: document.getElementById("extractStatusText"),
	extractErrorBanner: document.getElementById("extractErrorBanner"),
	extractedProjectText: document.getElementById("extractedProjectText"),
	applyExtractedProjectsButton: document.getElementById("applyExtractedProjectsButton"),
	readmeText: document.getElementById("readmeText"),
	ownership: document.getElementById("ownership"),
	problem: document.getElementById("problem"),
	decisions: document.getElementById("decisions"),
	outcomes: document.getElementById("outcomes"),
	extras: document.getElementById("extras"),
	generateButton: document.getElementById("generateButton"),
	statusText: document.getElementById("statusText"),
	errorBanner: document.getElementById("errorBanner"),
	resultEmpty: document.getElementById("resultEmpty"),
	resultContent: document.getElementById("resultContent"),
	bulletList: document.getElementById("bulletList"),
	copyButton: document.getElementById("copyButton"),
	conciseButton: document.getElementById("conciseButton"),
	technicalButton: document.getElementById("technicalButton"),
	generateInterviewButton: document.getElementById("generateInterviewButton"),
	interviewPanel: document.getElementById("interview-panel"),
	interviewStatusText: document.getElementById("interviewStatusText"),
	interviewErrorBanner: document.getElementById("interviewErrorBanner"),
	interviewQuestionEmpty: document.getElementById("interviewQuestionEmpty"),
	interviewQuestionList: document.getElementById("interviewQuestionList"),
	interviewFollowUpPanel: document.getElementById("interviewFollowUpPanel"),
	interviewFollowUpTitle: document.getElementById("interviewFollowUpTitle"),
	interviewFollowUpList: document.getElementById("interviewFollowUpList")
};

let currentMode = "readme";

function selectedRole() {
	return document.querySelector('input[name="targetRole"]:checked')?.value ?? "FRONTEND";
}

function buildAnswers() {
	return {
		ownership: elements.ownership.value.trim(),
		problem: elements.problem.value.trim(),
		decisions: elements.decisions.value.trim(),
		outcomes: elements.outcomes.value.trim(),
		extras: elements.extras.value.trim()
	};
}

function buildPayload() {
	return {
		targetRole: selectedRole(),
		readmeText: elements.readmeText.value.trim(),
		answers: buildAnswers()
	};
}

function validatePayload(payload) {
	if (payload.readmeText.length < 30) {
		return "请先上传 README，或粘贴不少于 30 个字符的项目文档内容。";
	}

	const optionalFields = Object.values(payload.answers);
	if (optionalFields.some((value) => value.length > 1000)) {
		return "补充信息单项最长不能超过 1000 个字符。";
	}

	return "";
}

function setMode(mode) {
	currentMode = mode;
	const isReadmeMode = mode === "readme";
	elements.readmeModePanel.hidden = !isReadmeMode;
	elements.resumeModePanel.hidden = isReadmeMode;
	elements.readmeModeTab.classList.toggle("is-active", isReadmeMode);
	elements.resumeModeTab.classList.toggle("is-active", !isReadmeMode);
	elements.readmeModeTab.setAttribute("aria-selected", String(isReadmeMode));
	elements.resumeModeTab.setAttribute("aria-selected", String(!isReadmeMode));
}

function setGenerateLoading(loading, message = "准备就绪，填写完成后即可开始生成。") {
	elements.generateButton.disabled = loading;
	elements.copyButton.disabled = loading;
	elements.conciseButton.disabled = loading;
	elements.technicalButton.disabled = loading;
	elements.generateButton.textContent = loading ? "生成中..." : "生成项目描述";
	elements.statusText.textContent = message;
}

function setExtractLoading(loading, message = "上传简历后，系统会先识别并提取其中的项目经历。") {
	elements.extractProjectsButton.disabled = loading;
	elements.applyExtractedProjectsButton.disabled = loading;
	elements.extractProjectsButton.textContent = loading ? "提取中..." : "提取项目经历";
	elements.extractStatusText.textContent = message;
}

function setInterviewLoading(loading, message = "先准备好项目内容，再继续生成技术面试题会更顺手。") {
	elements.generateInterviewButton.disabled = loading;
	elements.generateInterviewButton.textContent = loading ? "生成中..." : "生成技术面试题";
	elements.interviewStatusText.textContent = message;
}

function showError(message) {
	elements.errorBanner.hidden = false;
	elements.errorBanner.textContent = message;
}

function clearError() {
	elements.errorBanner.hidden = true;
	elements.errorBanner.textContent = "";
}

function showExtractError(message) {
	elements.extractErrorBanner.hidden = false;
	elements.extractErrorBanner.textContent = message;
}

function clearExtractError() {
	elements.extractErrorBanner.hidden = true;
	elements.extractErrorBanner.textContent = "";
}

function showInterviewError(message) {
	elements.interviewErrorBanner.hidden = false;
	elements.interviewErrorBanner.textContent = message;
}

function clearInterviewError() {
	elements.interviewErrorBanner.hidden = true;
	elements.interviewErrorBanner.textContent = "";
}

function renderBullets(bullets) {
	elements.bulletList.innerHTML = "";
	bullets.forEach((bullet) => {
		const item = document.createElement("li");
		item.textContent = bullet;
		elements.bulletList.appendChild(item);
	});
	elements.resultEmpty.hidden = true;
	elements.resultContent.hidden = false;
}

function resetInterviewState() {
	clearInterviewError();
	elements.interviewQuestionList.hidden = true;
	elements.interviewQuestionList.innerHTML = "";
	elements.interviewQuestionEmpty.hidden = false;
	elements.interviewFollowUpPanel.hidden = true;
	elements.interviewFollowUpTitle.textContent = "继续深挖当前题目";
	elements.interviewFollowUpList.innerHTML = "";
	setInterviewLoading(false);
}

function renderInterviewQuestions(questions) {
	elements.interviewQuestionList.innerHTML = "";
	questions.forEach((item) => {
		const card = document.createElement("article");
		card.className = "interview-question-card";
		card.innerHTML = `
			<div class="question-card-head">
				<span class="question-tag">${item.id || "题目"}</span>
				<h4>${item.question || ""}</h4>
			</div>
			<p class="question-meta"><strong>考察点：</strong>${item.intent || "围绕项目实现继续展开"}</p>
			<p class="question-meta"><strong>回答思路：</strong>${item.answerGuide || "结合项目方案、取舍和结果展开说明"}</p>
			<button class="secondary-button follow-up-button" type="button" data-question="${encodeURIComponent(item.question || "")}">继续深挖</button>
		`;
		elements.interviewQuestionList.appendChild(card);
	});

	elements.interviewQuestionEmpty.hidden = true;
	elements.interviewQuestionList.hidden = false;
}

function renderInterviewFollowUps(question, followUps) {
	elements.interviewFollowUpTitle.textContent = `围绕“${question}”继续深挖`;
	elements.interviewFollowUpList.innerHTML = "";

	followUps.forEach((item) => {
		const listItem = document.createElement("li");
		listItem.className = "follow-up-item";
		listItem.innerHTML = `
			<h4>${item.question || ""}</h4>
			<p><strong>考察点：</strong>${item.intent || "继续追问你的技术判断与权衡"}</p>
			<p><strong>回答思路：</strong>${item.answerGuide || "结合你的项目方案、问题边界和取舍来回答"}</p>
		`;
		elements.interviewFollowUpList.appendChild(listItem);
	});

	elements.interviewFollowUpPanel.hidden = false;
}

async function requestBullets() {
	clearError();
	const payload = buildPayload();
	const validationMessage = validatePayload(payload);
	if (validationMessage) {
		showError(validationMessage);
		return;
	}

	setGenerateLoading(true, "正在分析项目内容并生成简历描述...");

	try {
		const response = await fetch("/api/resume/project-bullets", {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(payload)
		});

		const data = await response.json().catch(() => ({}));
		if (!response.ok) {
			throw new Error(data.error || "生成失败，请稍后重试。");
		}

		const bullets = Array.isArray(data.bullets) ? data.bullets : [];
		if (bullets.length === 0) {
			throw new Error("接口已返回结果，但没有解析出有效的项目描述。");
		}

		renderBullets(bullets);
		resetInterviewState();
		setGenerateLoading(false, `已生成 ${bullets.length} 条项目描述，可直接复制使用。`);
		document.getElementById("result-panel").scrollIntoView({ behavior: "smooth", block: "start" });
	}
	catch (error) {
		console.error("resume-bullets request failed", error);
		setGenerateLoading(false, "生成失败，请检查输入后重试。");
		showError(error.message || "生成失败，请稍后重试。");
	}
}

async function requestInterviewQuestions() {
	clearInterviewError();
	const payload = buildPayload();
	const validationMessage = validatePayload(payload);
	if (validationMessage) {
		showInterviewError(validationMessage);
		return;
	}

	setInterviewLoading(true, "正在生成与你项目相关的技术面试题...");
	elements.interviewFollowUpPanel.hidden = true;

	try {
		const response = await fetch("/api/interview/project-questions", {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(payload)
		});

		const data = await response.json().catch(() => ({}));
		if (!response.ok) {
			throw new Error(data.error || "生成技术面试题失败，请稍后重试。");
		}

		const questions = Array.isArray(data.questions) ? data.questions : [];
		if (questions.length === 0) {
			throw new Error("接口已返回结果，但没有解析出有效的面试题。");
		}

		renderInterviewQuestions(questions);
		setInterviewLoading(false, `已生成 ${questions.length} 道技术面试题，点击任意题目可继续深挖。`);
		elements.interviewPanel.scrollIntoView({ behavior: "smooth", block: "start" });
	}
	catch (error) {
		console.error("project-interview questions request failed", error);
		setInterviewLoading(false, "技术面试题生成失败，请稍后再试。");
		showInterviewError(error.message || "技术面试题生成失败，请稍后再试。");
	}
}

async function requestInterviewFollowUps(question) {
	clearInterviewError();
	const payload = {
		...buildPayload(),
		selectedQuestion: question
	};
	const validationMessage = validatePayload(payload);
	if (validationMessage) {
		showInterviewError(validationMessage);
		return;
	}

	setInterviewLoading(true, `正在围绕“${question}”生成追问...`);

	try {
		const response = await fetch("/api/interview/project-questions/follow-up", {
			method: "POST",
			headers: {
				"Content-Type": "application/json"
			},
			body: JSON.stringify(payload)
		});

		const data = await response.json().catch(() => ({}));
		if (!response.ok) {
			throw new Error(data.error || "生成追问失败，请稍后重试。");
		}

		const followUps = Array.isArray(data.followUps) ? data.followUps : [];
		if (followUps.length === 0) {
			throw new Error("接口已返回结果，但没有解析出有效的追问内容。");
		}

		renderInterviewFollowUps(data.question || question, followUps);
		setInterviewLoading(false, "已生成当前题目的深挖追问，可按回答思路继续练习。");
		elements.interviewFollowUpPanel.scrollIntoView({ behavior: "smooth", block: "start" });
	}
	catch (error) {
		console.error("project-interview follow-up request failed", error);
		setInterviewLoading(false, "追问生成失败，请稍后再试。");
		showInterviewError(error.message || "追问生成失败，请稍后再试。");
	}
}

async function requestExtractProjects() {
	clearExtractError();
	const formData = new FormData();
	const resumeText = elements.resumeText.value.trim();
	const resumeFile = elements.resumeFileInput.files?.[0];

	if (!resumeFile && !resumeText) {
		showExtractError("请上传简历文件或粘贴简历文本。");
		return;
	}

	if (resumeFile) {
		formData.append("resumeFile", resumeFile);
	}

	if (resumeText) {
		formData.append("resumeText", resumeText);
	}

	setExtractLoading(true, "正在识别简历中的项目经历...");

	try {
		const response = await fetch("/api/resume/extract-projects", {
			method: "POST",
			body: formData
		});

		const data = await response.json().catch(() => ({}));
		if (!response.ok) {
			throw new Error(data.error || "项目经历提取失败，请稍后重试。");
		}

		elements.extractedProjectText.value = data.projectText || "";
		setExtractLoading(false, data.message || "已完成项目经历提取，请确认内容后再用于优化。");
		if (!data.hasProjects) {
			showExtractError(data.message || "未识别到明显的项目经历，请手动补充后再继续。");
		}
	}
	catch (error) {
		console.error("resume project extraction failed", error);
		setExtractLoading(false, "项目经历提取失败，请稍后再试。");
		showExtractError(error.message || "项目经历提取失败，请稍后再试。");
	}
}

async function readUploadedFile(file, targetTextarea, metaElement, successPrefix) {
	const text = await file.text();
	targetTextarea.value = text;
	metaElement.textContent = `${successPrefix}${file.name}`;
}

function applyExtractedProjects() {
	const extractedText = elements.extractedProjectText.value.trim();
	if (extractedText.length < 30) {
		showExtractError("请先提取或补充足够的项目经历内容，再用于优化。");
		return;
	}

	elements.readmeText.value = extractedText;
	setMode("readme");
	clearExtractError();
	elements.statusText.textContent = "已将提取结果回填到项目文档区域，可以直接生成项目描述。";
	document.getElementById("workspace").scrollIntoView({ behavior: "smooth", block: "start" });
}

elements.readmeModeTab.addEventListener("click", () => setMode("readme"));
elements.resumeModeTab.addEventListener("click", () => setMode("resume"));

elements.fileInput.addEventListener("change", async (event) => {
	const file = event.target.files?.[0];
	if (!file) {
		return;
	}

	clearError();
	try {
		await readUploadedFile(file, elements.readmeText, elements.fileMeta, "已加载文件：");
	}
	catch (_error) {
		showError("文件读取失败，请改为粘贴项目文档内容。");
	}
});

elements.resumeFileInput.addEventListener("change", async (event) => {
	const file = event.target.files?.[0];
	if (!file) {
		return;
	}

	clearExtractError();
	elements.resumeFileMeta.textContent = `已选择简历：${file.name}`;
	elements.extractStatusText.textContent = "已选择简历文件，可以直接点击“提取项目经历”。";
});

elements.extractProjectsButton.addEventListener("click", requestExtractProjects);
elements.applyExtractedProjectsButton.addEventListener("click", applyExtractedProjects);
elements.generateButton.addEventListener("click", requestBullets);
elements.generateInterviewButton.addEventListener("click", requestInterviewQuestions);

elements.interviewQuestionList.addEventListener("click", async (event) => {
	const target = event.target.closest(".follow-up-button");
	if (!target) {
		return;
	}

	const question = decodeURIComponent(target.dataset.question || "");
	if (!question) {
		showInterviewError("当前题目内容为空，暂时无法继续深挖。");
		return;
	}

	await requestInterviewFollowUps(question);
});

elements.copyButton.addEventListener("click", async () => {
	const text = Array.from(elements.bulletList.querySelectorAll("li"))
		.map((item) => `- ${item.textContent}`)
		.join("\n");

	if (!text) {
		showError("当前还没有可复制的内容。");
		return;
	}

	try {
		await navigator.clipboard.writeText(text);
		elements.statusText.textContent = "结果已复制到剪贴板。";
	}
	catch (_error) {
		showError("复制失败，请手动选择文本复制。");
	}
});

elements.conciseButton.addEventListener("click", async () => {
	elements.extras.value = [
		elements.extras.value.trim(),
		"请把输出写得更简洁一些。"
	].filter(Boolean).join("\n");
	await requestBullets();
});

elements.technicalButton.addEventListener("click", async () => {
	elements.extras.value = [
		elements.extras.value.trim(),
		"请更强调技术亮点和工程决策。"
	].filter(Boolean).join("\n");
	await requestBullets();
});

setMode("readme");
setGenerateLoading(false);
setExtractLoading(false);
setInterviewLoading(false);
