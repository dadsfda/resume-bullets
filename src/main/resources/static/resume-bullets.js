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
	technicalButton: document.getElementById("technicalButton")
};

function selectedRole() {
	return document.querySelector('input[name="targetRole"]:checked')?.value ?? "FRONTEND";
}

function setLoading(loading, message = "\u51c6\u5907\u5c31\u7eea\uff0c\u586b\u5199\u5b8c\u6210\u540e\u5373\u53ef\u5f00\u59cb\u751f\u6210\u3002") {
	elements.generateButton.disabled = loading;
	elements.copyButton.disabled = loading;
	elements.conciseButton.disabled = loading;
	elements.technicalButton.disabled = loading;
	elements.generateButton.textContent = loading
		? "\u751f\u6210\u4e2d..."
		: "\u751f\u6210\u9879\u76ee\u63cf\u8ff0";
	elements.statusText.textContent = message;
}

function showError(message) {
	elements.errorBanner.hidden = false;
	elements.errorBanner.textContent = message;
}

function clearError() {
	elements.errorBanner.hidden = true;
	elements.errorBanner.textContent = "";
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
		return "\u8bf7\u5148\u4e0a\u4f20 README\uff0c\u6216\u7c98\u8d34\u4e0d\u5c11\u4e8e 30 \u4e2a\u5b57\u7b26\u7684\u9879\u76ee\u6587\u6863\u3002";
	}

	const optionalFields = [
		payload.answers.ownership,
		payload.answers.problem,
		payload.answers.decisions,
		payload.answers.outcomes,
		payload.answers.extras
	];

	if (optionalFields.some((value) => value.length > 1000)) {
		return "\u8865\u5145\u4fe1\u606f\u5355\u9879\u6700\u591a\u4e0d\u80fd\u8d85\u8fc7 1000 \u4e2a\u5b57\u7b26\u3002";
	}
	return "";
}

async function requestBullets() {
	clearError();
	const payload = buildPayload();
	const validationMessage = validatePayload(payload);
	if (validationMessage) {
		showError(validationMessage);
		return;
	}

	setLoading(true, "\u6b63\u5728\u5206\u6790\u9879\u76ee\u5185\u5bb9\u5e76\u751f\u6210\u7b80\u5386\u63cf\u8ff0...");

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
			throw new Error(data.error || "\u751f\u6210\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5\u3002");
		}

		const bullets = Array.isArray(data.bullets) ? data.bullets : [];
		if (bullets.length === 0) {
			throw new Error("\u63a5\u53e3\u5df2\u8fd4\u56de\u7ed3\u679c\uff0c\u4f46\u6ca1\u6709\u89e3\u6790\u51fa\u6709\u6548\u7684\u9879\u76ee\u63cf\u8ff0\u3002");
		}

		renderBullets(bullets);
		setLoading(false, `\u5df2\u751f\u6210 ${bullets.length} \u6761\u9879\u76ee\u63cf\u8ff0\uff0c\u53ef\u76f4\u63a5\u590d\u5236\u4f7f\u7528\u3002`);
		document.getElementById("result-panel").scrollIntoView({ behavior: "smooth", block: "start" });
	}
	catch (error) {
		console.error("resume-bullets request failed", error);
		setLoading(false, "\u751f\u6210\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u8f93\u5165\u540e\u91cd\u8bd5\u3002");
		showError(error.message || "\u751f\u6210\u5931\u8d25\uff0c\u8bf7\u7a0d\u540e\u91cd\u8bd5\u3002");
	}
}

async function readUploadedFile(file) {
	const text = await file.text();
	elements.readmeText.value = text;
	elements.fileMeta.textContent = `\u5df2\u52a0\u8f7d\u6587\u4ef6\uff1a${file.name}`;
}

elements.fileInput.addEventListener("change", async (event) => {
	const file = event.target.files?.[0];
	if (!file) {
		return;
	}

	clearError();
	try {
		await readUploadedFile(file);
	}
	catch (_error) {
		showError("\u6587\u4ef6\u8bfb\u53d6\u5931\u8d25\uff0c\u8bf7\u6539\u4e3a\u7c98\u8d34\u9879\u76ee\u6587\u6863\u5185\u5bb9\u3002");
	}
});

elements.generateButton.addEventListener("click", requestBullets);

elements.copyButton.addEventListener("click", async () => {
	const text = Array.from(elements.bulletList.querySelectorAll("li"))
		.map((item) => `- ${item.textContent}`)
		.join("\n");

	if (!text) {
		showError("\u5f53\u524d\u8fd8\u6ca1\u6709\u53ef\u590d\u5236\u7684\u5185\u5bb9\u3002");
		return;
	}

	try {
		await navigator.clipboard.writeText(text);
		elements.statusText.textContent = "\u7ed3\u679c\u5df2\u590d\u5236\u5230\u526a\u8d34\u677f\u3002";
	}
	catch (_error) {
		showError("\u590d\u5236\u5931\u8d25\uff0c\u8bf7\u624b\u52a8\u9009\u62e9\u6587\u672c\u590d\u5236\u3002");
	}
});

elements.conciseButton.addEventListener("click", async () => {
	elements.extras.value = [
		elements.extras.value.trim(),
		"\u8bf7\u628a\u8f93\u51fa\u5199\u5f97\u66f4\u7b80\u6d01\u4e00\u4e9b\u3002"
	].filter(Boolean).join("\n");
	await requestBullets();
});

elements.technicalButton.addEventListener("click", async () => {
	elements.extras.value = [
		elements.extras.value.trim(),
		"\u8bf7\u66f4\u5f3a\u8c03\u6280\u672f\u4eae\u70b9\u548c\u5de5\u7a0b\u51b3\u7b56\u3002"
	].filter(Boolean).join("\n");
	await requestBullets();
});

setLoading(false);
