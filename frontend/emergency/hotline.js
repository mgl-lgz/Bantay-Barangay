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
        if (navigator.clipboard?.writeText) {
            try {
                await navigator.clipboard.writeText(number.value);
                feedback.textContent = "Number copied.";
                return;
            } catch {
                // A phone browser can offer selection-based copying even if clipboard access is denied.
            }
        }
        number.focus();
        number.select();
        try {
            if (document.execCommand("copy")) {
                feedback.textContent = "Number copied.";
                button.focus();
                return;
            }
        } catch {
            // Keep the number selected when the device requires its system Copy command.
        }
        feedback.textContent = "Use your device’s Copy option for the selected number.";
    });

    item.append(label, " ", button, " ", feedback);
    return item;
}
