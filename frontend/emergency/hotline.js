// Append one item per hotline to the Emergency screen's list.
export function createHotlineItem({ officeName, phoneNumber }) {
    const item = document.createElement("li");
    const label = document.createElement("label");
    label.textContent = officeName + " ";

    const number = document.createElement("input");
    number.type = "tel";
    number.readOnly = true;
    number.value = phoneNumber;
    label.append(number);

    const button = document.createElement("button");
    button.type = "button";
    button.textContent = "Copy number";
    button.setAttribute("aria-label", "Copy number for " + officeName);

    const feedback = document.createElement("span");
    feedback.setAttribute("role", "status");

    button.addEventListener("click", async () => {
        feedback.textContent = "";
        try {
            if (navigator.clipboard?.writeText) {
                await navigator.clipboard.writeText(number.value);
            } else {
                // Some browsers only support copying selected text on a local HTTP site.
                number.focus();
                number.select();
                if (!document.execCommand("copy")) {
                    feedback.textContent = "Select the number and use Copy.";
                    return;
                }
                button.focus();
            }
            feedback.textContent = "Number copied.";
        } catch {
            number.focus();
            number.select();
            feedback.textContent = "Use your device’s Copy option for the selected number.";
        }
    });

    item.append(label, " ", button, " ", feedback);
    return item;
}
