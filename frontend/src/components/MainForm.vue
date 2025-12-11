<template>
    <div id="main-table">
        <div class="gui-element" id="input-block">
            <div id="form">

                <label id="x-label" for="x-inp">Выберите X-координату</label>
                <div>
                    <input type="text" placeholder="Введите X в (-3...5)" class="choose_input" id="x-inp" name="x"
                           @input="handleXInputChange"/>
                </div>

                <label id="y-label" for="y-inp">Выберите Y-координату</label>
                <div>
                    <input type="text" placeholder="Введите Y в (-5...5)" class="choose_input" id="y-inp" name="y"
                           @input="handleYInputChange"/>
                </div>

                <label id="r-label" for="r-inp">Выберите R</label>
                <div>
                    <input type="text" placeholder="Введите R в (-3...5)" class="choose_input" id="r-inp" name="r"
                           @input="handleRInputChange"/>
                </div>
                <input type="button" value="Отправить" class="submit_button" id="submitButton" @click="handleFormSubmit"/>
                <p class="error_text" id="Incorrect">{{ errorMessage }}</p>
            </div>
        </div>

        <div class="gui-element" id="visualization-block">
            <div id="frame">
                <canvas id="figureCanvas" width="100" height="100" @click="handleCanvasClick"/>
            </div>
        </div>
    </div>

    <div id="clearButton">
        <input type="button" value="Очистить таблицу" @click="handleClearButtonClick">
    </div>

    <DataTable :shots="this.shots"/>
</template>

<script>
import axios from 'axios';
import DataTable from './DataTable.vue';

export default {
    components: {DataTable},
    data() {
        return {
            x: null,
            y: null,
            r: null,
            xInput: null,
            yInput: null,
            rInput: null,
            canvas: null,
            ctx: null,
            intervalSize: null,
            errorMessage: "",
            shots: []
        }
    },
    mounted() {
        this.getUserShots();

        this.xInput = document.getElementById('x-inp');
        this.yInput = document.getElementById('y-inp');
        this.rInput = document.getElementById('r-inp');

        this.canvas = document.getElementById('figureCanvas');
        this.canvas.width = this.canvas.parentElement.offsetWidth;
        this.canvas.height = this.canvas.parentElement.offsetHeight;
        this.ctx = this.canvas.getContext('2d');
        this.intervalSize = this.canvas.height / 10;
        this.drawCoordinateLines();
    },
    methods: {
        filterInput(value) {
            // Удаляем все символы, кроме цифр, точки, запятой и знака минус
            value = value.replace(/[^0-9.,-]/g, '');

            // Заменяем запятые на точки
            value = value.replace(/,/g, '.');

            // Проверяем, чтобы минус был только один и только в начале
            const minusCount = (value.match(/-/g) || []).length;
            if (minusCount > 1) {
                // Оставляем только первый минус в начале
                value = '-' + value.replace(/-/g, '');
            }

            // Проверяем, чтобы точка была только одна
            const parts = value.split('.');
            if (parts.length > 2) {
                value = parts[0] + '.' + parts.slice(1).join('');
            }

            // Убираем минус, если он не в начале
            if (value.indexOf('-') > 0) {
                value = value.replace(/-/g, '');
            }

            return value;
        },
        validateRange(value, min, max) {
            if (value === "") return false;
            const numValue = parseFloat(value);
            return !isNaN(numValue) && numValue >= min && numValue <= max;
        },
        handleInput(inputElement, min, max) {
            let value = inputElement.value;

            // Фильтруем ввод
            value = this.filterInput(value);
            inputElement.value = value;

            // Проверяем диапазон
            if (this.validateRange(value, min, max)) {
                inputElement.classList.remove("incorrect");
                return parseFloat(value);
            } else {
                inputElement.classList.add("incorrect");
                return null;
            }
        },
        handleXInputChange() {
            this.x = this.handleInput(this.xInput, -3, 5);
        },
        handleYInputChange() {
            this.y = this.handleInput(this.yInput, -5, 5);
        },
        handleRInputChange() {
            const oldR = this.r;
            this.r = this.handleInput(this.rInput, -3, 5);

            // Очищаем и перерисовываем canvas если значение R изменилось
            if (oldR !== this.r) {
                this.clearCanvas();
                this.drawCoordinateLines();

                if (this.r !== null && this.r > 0) {
                    this.drawArea(this.r);
                    for (let shot of this.shots) {
                        if (shot.r == this.r) {
                            this.drawPoint(shot.x, shot.y, shot.result);
                        }
                    }
                }
            }
        },
        async handleCanvasClick(event) {
            const rect = this.canvas.getBoundingClientRect();
            let x = event.clientX - rect.left;
            let y = event.clientY - rect.top;
            let xMapped = (x - this.canvas.width / 2) / this.intervalSize;
            let yMapped = (this.canvas.height / 2 - y) / this.intervalSize;
            if (this.r == null) {
                this.errorMessage = "Не задан параметр R!"
                return;
            }
            if (this.r <= 0) {
                this.errorMessage = "R должен быть положительным!"
                return;
            }
            try {
                const response = await axios.post('/backend/api/shots/add', {
                    "x": xMapped,
                    "y": yMapped,
                    "r": this.r,
                    "byAreaClick": true
                });
                this.shots.push({
                    "x": response.data.x,
                    "y": response.data.y,
                    "r": response.data.r,
                    "result": response.data.result
                });
                this.drawPoint(response.data.x, response.data.y, response.data.result);
                this.errorMessage = "";
            } catch (error) {
                this.errorMessage = error.response.data.message;
            }
        },
        async handleFormSubmit() {
            if (this.x == null) {
                this.errorMessage = "Координата X не задана или некорректна"
                return;
            }
            if (this.r == null) {
                this.errorMessage = "Параметр R не задан или некорректен"
                return;
            }
            if (this.y == null) {
                this.errorMessage = "Координата Y не задана или некорректна"
                return;
            }
            if (this.r <= 0) {
                this.errorMessage = "R должен быть положительным!"
                return;
            }
            try {
                const response = await axios.post('/backend/api/shots/add', {
                    "x": this.x,
                    "y": this.y,
                    "r": this.r,
                    "byAreaClick": false
                });
                this.shots.push({
                    "x": this.x,
                    "y": this.y,
                    "r": this.r,
                    "result": response.data.result
                });
                this.drawPoint(response.data.x, response.data.y, response.data.result);
                this.errorMessage = "";
            } catch (error) {
                this.errorMessage = error.response.data.message;
            }
        },
        async getUserShots() {
            try {
                const response = await axios.get("/backend/api/shots");
                for (let shot of response.data) {
                    this.shots.push({
                        "x": shot.x,
                        "y": shot.y,
                        "r": shot.r,
                        "result": shot.result,
                    });
                }
            } catch (error) {
                console.error(error);
            }
        },
        async handleClearButtonClick() {
            try {
                const response = await axios.delete("/backend/api/shots/clear");
                this.shots.length = 0;
                this.clearCanvas();
                if (this.r > 0) {
                    this.drawArea(this.r);
                } else {
                    this.drawCoordinateLines();
                }
            } catch (error) {
                console.error(error);
            }
        },
        drawArea(r) {
            this.clearCanvas();
            // rectangle
            this.ctx.fillStyle = "#2130ff";
            this.ctx.fillRect(this.canvas.width / 2, this.canvas.height / 2, this.intervalSize * r, this.intervalSize * r);

            // circle-sector
            this.ctx.beginPath()
            this.ctx.moveTo(this.canvas.width / 2, this.canvas.height / 2);
            this.ctx.lineTo(this.canvas.width / 2, this.canvas.height / 2 + this.intervalSize * r);
            this.ctx.moveTo(this.canvas.width / 2, this.canvas.height / 2);
            this.ctx.lineTo(this.canvas.width / 2 + this.intervalSize * r, this.canvas.height / 2);
            this.ctx.arc(this.canvas.width / 2, this.canvas.height / 2, this.intervalSize * r, 0.5 * Math.PI, -0.5 * Math.PI, true);
            this.ctx.closePath();
            this.ctx.fill();

            // triangle
            this.ctx.beginPath()
            this.ctx.moveTo(this.canvas.width / 2 - this.intervalSize * r, this.canvas.height / 2);
            this.ctx.lineTo(this.canvas.width / 2, this.canvas.height / 2);
            this.ctx.lineTo(this.canvas.width / 2, this.canvas.height / 2 - this.intervalSize * r);
            this.ctx.closePath();
            this.ctx.fill();

            this.drawCoordinateLines();
        },

        clearCanvas() {
            this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);
        },

        drawCoordinateLines() {
            // draw coordinates plane
            this.ctx.beginPath()
            this.ctx.fillStyle = "#000";

            this.ctx.moveTo(this.canvas.width / 2, 0);
            this.ctx.lineTo(this.canvas.width / 2, this.canvas.height);

            this.ctx.moveTo(0, this.canvas.height / 2);
            this.ctx.lineTo(this.canvas.width, this.canvas.height / 2);

            this.ctx.moveTo(this.canvas.width / 2, 0);
            this.ctx.lineTo(this.canvas.width / 2 + 10, 15);

            this.ctx.moveTo(this.canvas.width / 2, 0);
            this.ctx.lineTo(this.canvas.width / 2 - 10, 15);

            this.ctx.moveTo(this.canvas.width, this.canvas.height / 2);
            this.ctx.lineTo(this.canvas.width - 15, this.canvas.height / 2 + 10);

            this.ctx.moveTo(this.canvas.width, this.canvas.height / 2);
            this.ctx.lineTo(this.canvas.width - 15, this.canvas.height / 2 - 10);

            for (let i = -4; i <= 4; i++) {
                if (i === 0) {
                    continue
                }
                this.ctx.moveTo(this.canvas.width / 2 - 7, this.canvas.height / 2 + this.intervalSize * i);
                this.ctx.lineTo(this.canvas.width / 2 + 7, this.canvas.height / 2 + this.intervalSize * i);

                this.ctx.moveTo(this.canvas.width / 2 + this.intervalSize * i, this.canvas.height / 2 - 7);
                this.ctx.lineTo(this.canvas.width / 2 + this.intervalSize * i, this.canvas.height / 2 + 7);
            }

            // text
            this.ctx.font = "18px Arial";
            for (let i = -4; i <= 4; i++) {
                if (i === 0) {
                    continue;
                }
                if (i < 0) {
                    this.ctx.fillText(i.toString(), this.canvas.width / 2 + this.intervalSize * i - 11, this.canvas.height / 2 - 10);
                    this.ctx.fillText(i.toString(), this.canvas.width / 2 - 25, this.canvas.height / 2 - this.intervalSize * i + 7);
                } else {
                    this.ctx.fillText(i.toString(), this.canvas.width / 2 + this.intervalSize * i - 6, this.canvas.height / 2 - 10);
                    this.ctx.fillText(i.toString(), this.canvas.width / 2 - 20, this.canvas.height / 2 - this.intervalSize * i + 7);
                }
            }
            this.ctx.closePath();
            this.ctx.stroke();
        },

        drawPoint(x, y, result) {
            if (result) {
                this.ctx.fillStyle = "#2fc908";
            } else {
                this.ctx.fillStyle = "#ff0000";
            }
            this.ctx.beginPath();
            this.ctx.arc(this.canvas.width / 2 + x * this.intervalSize, this.canvas.height / 2 - y * this.intervalSize, 3, 0, Math.PI * 2);
            this.ctx.closePath();
            this.ctx.fill();
        }
    }
}
</script>