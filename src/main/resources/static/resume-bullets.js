const elements = {
	fileInput: document.getElementById("readmeFile"),
	fileMeta: document.getElementById("fileMeta"),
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

let interviewQuestionState = [];
let activeFollowUpQuestion = "";

function selectedRole() {
	return document.querySelector('input[name="targetRole"]:checked')?.value ?? "FRONTEND";
}

function buildPayload() {
	return {
		targetRole: selectedRole(),
		readmeText: elements.readmeText.value.trim(),
		answers: {
			ownership: elements.ownership.value.trim(),
			problem: elements.problem.value.trim(),
			decisions: elements.decisions.value.trim(),
			outcomes: elements.outcomes.value.trim(),
			extras: elements.extras.value.trim()
		}
	};
}

function validatePayload(payload) {
	if (payload.readmeText.length < 30) {
		return "请先上传 README，或粘贴不少于 30 个字符的项目文档。";
	}

	const optionalFields = [
		payload.answers.ownership,
		payload.answers.problem,
		payload.answers.decisions,
		payload.answers.outcomes,
		payload.answers.extras
	];

	if (optionalFields.some((value) => value.length > 1000)) {
		return "补充信息单项最多不能超过 1000 个字符。";
	}

	return "";
}

function setGenerateLoading(loading, message = "准备就绪，填写完成后即可开始生成。") {
	elements.generateButton.disabled = loading;
	elements.copyButton.disabled = loading;
	elements.conciseButton.disabled = loading;
	elements.technicalButton.disabled = loading;
	elements.generateButton.textContent = loading ? "生成中..." : "生成项目描述";
	elements.statusText.textContent = message;
}

function setInterviewLoading(loading, message = "先生成项目描述后，再继续生成技术面试题会更顺手。") {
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
	interviewQuestionState = [];
	activeFollowUpQuestion = "";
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
				<span class="question-tag">${item.id || "题"}</span>
				<h4>${item.question || ""}</h4>
			</div>
			<p class="question-meta"><strong>考察点：</strong>${item.intent || "围绕项目实现展开"}</p>
			<p class="question-meta"><strong>回答思路：</strong>${item.answerGuide || "结合项目实际方案、权衡和结果展开说明。"}</p>
			<button class="secondary-button follow-up-button" type="button" data-question="${encodeURIComponent(item.question || "")}">继续深挖</button>
		`;
		elements.interviewQuestionList.appendChild(card);
	});

	elements.interviewQuestionEmpty.hidden = true;
	elements.interviewQuestionList.hidden = false;
}

function renderInterviewFollowUps(question, followUps) {
	activeFollowUpQuestion = question;
	elements.interviewFollowUpTitle.textContent = `围绕“${question}”继续深挖`;
	elements.interviewFollowUpList.innerHTML = "";

	followUps.forEach((item) => {
		const listItem = document.createElement("li");
		listItem.className = "follow-up-item";
		listItem.innerHTML = `
			<h4>${item.question || ""}</h4>
			<p><strong>考察点：</strong>${item.intent || "继续追问你的技术判断与权衡。"}</p>
			<p><strong>回答思路：</strong>${item.answerGuide || "结合你的项目方案、问题边界和取舍来回答。"}</p>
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

		interviewQuestionState = questions;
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
		setInterviewLoading(false, "已生成当前题目的深挖追问，可继续按回答思路练习。");
		elements.interviewFollowUpPanel.scrollIntoView({ behavior: "smooth", block: "start" });
	}
	catch (error) {
		console.error("project-interview follow-up request failed", error);
		setInterviewLoading(false, "追问生成失败，请稍后再试。");
		showInterviewError(error.message || "追问生成失败，请稍后再试。");
	}
}

async function readUploadedFile(file) {
	const text = await file.text();
	elements.readmeText.value = text;
	elements.fileMeta.textContent = `已加载文件：${file.name}`;
}

elements.fileInput.addEventListener("change", async (event) => {
	const file = event.target.files?.[0];
	if (!file) {
		return;
	}

	clearError();
	clearInterviewError();
	try {
		await readUploadedFile(file);
	}
	catch (_error) {
		showError("文件读取失败，请改为粘贴项目文档内容。");
	}
});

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

setGenerateLoading(false);
setInterviewLoading(false);
