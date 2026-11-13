<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Monsters Inc. - Acceso al Nivel de Sustos</title>
    <link href="https://fonts.googleapis.com/css2?family=Creepster&display=swap" rel="stylesheet">
    <style>
        :root {
            --bg: #0d1117;
            --surface: #161b22;
            --border: #30363d;
            --accent: #00ff66;
            --text: #c9d1d9;
            --muted: #8b949e;
            --danger: #ff4444;
        }
        * { box-sizing: border-box; }
        body {
            background-color: var(--bg);
            color: #ffffff;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
            margin: 0;
            padding: 24px 16px;
        }
        .login-container {
            background: var(--surface);
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 0 20px rgba(0, 255, 102, 0.1);
            border: 1px solid var(--border);
            width: 100%;
            max-width: 380px;
            text-align: center;
        }
        .login-container h1 {
            font-family: 'Creepster', system-ui;
            font-size: clamp(2.25rem, 8vw, 3rem);
            color: var(--accent);
            margin: 0 0 5px;
            text-shadow: 0 0 10px rgba(0, 255, 102, 0.5);
            letter-spacing: 2px;
        }
        .login-container p.subtitle {
            color: var(--muted);
            margin: 0 0 30px;
            font-size: 0.9rem;
        }
        .input-group {
            margin-bottom: 20px;
            text-align: left;
        }
        .input-group label {
            display: block;
            margin-bottom: 8px;
            color: var(--text);
            font-size: 0.9rem;
            font-weight: bold;
        }
        .input-group input {
            width: 100%;
            padding: 12px;
            background-color: var(--bg);
            border: 1px solid var(--border);
            border-radius: 6px;
            color: #ffffff;
            font-size: 1rem;
            transition: border-color 0.2s, box-shadow 0.2s;
        }
        .input-group input:focus {
            outline: none;
            border-color: var(--accent);
            box-shadow: 0 0 8px rgba(0, 255, 102, 0.3);
        }
        .password-wrapper { position: relative; }
        .password-wrapper input { padding-right: 46px; }
        .toggle-password {
            position: absolute;
            top: 50%;
            right: 8px;
            transform: translateY(-50%);
            background: transparent;
            border: none;
            color: var(--muted);
            cursor: pointer;
            padding: 6px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 4px;
        }
        .toggle-password:hover,
        .toggle-password:focus-visible {
            color: var(--accent);
            outline: none;
        }
        .btn-submit {
            width: 100%;
            padding: 12px;
            background-color: var(--accent);
            color: var(--bg);
            font-weight: bold;
            font-size: 1.1rem;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            transition: background-color 0.2s, transform 0.1s;
            margin-top: 10px;
            font-family: inherit;
        }
        .btn-submit:hover { background-color: #00cc52; }
        .btn-submit:active { transform: scale(0.98); }
        .btn-submit:disabled { opacity: 0.7; cursor: wait; }
        .spinner-login {
            display: inline-block;
            width: 16px;
            height: 16px;
            border: 2px solid rgba(0, 0, 0, 0.25);
            border-right-color: transparent;
            border-radius: 50%;
            vertical-align: -3px;
            margin-right: 8px;
            animation: login-spin 0.65s linear infinite;
        }
        @keyframes login-spin { to { transform: rotate(360deg); } }
        .error-msg {
            color: var(--danger);
            background: rgba(255, 68, 68, 0.1);
            border: 1px solid var(--danger);
            padding: 10px;
            border-radius: 6px;
            margin-bottom: 20px;
            font-size: 0.9rem;
            text-align: left;
        }
        .validation-msg {
            color: var(--danger);
            font-size: 0.8rem;
            margin-top: 6px;
            min-height: 1em;
        }
        .back-link {
            display: inline-block;
            margin-top: 18px;
            color: var(--muted);
            font-size: 0.85rem;
            text-decoration: none;
        }
        .back-link:hover { color: var(--accent); }
        @media (max-width: 480px) {
            .login-container { padding: 28px 22px; }
        }
    </style>
</head>
<body>

    <div class="login-container">
        <h1>Monsters Inc.</h1>
        <p class="subtitle">Portal del Nivel de Sustos</p>

        <%-- Mensajes de error atrapados de la URL --%>
        <%
            String error = request.getParameter("error");
            if (error != null) {
                if (error.equals("1")) {
                    out.print("<div class='error-msg'>Legajo o contraseña incorrectos.</div>");
                } else if (error.equals("formato_invalido")) {
                    out.print("<div class='error-msg'>El legajo debe ser un número válido.</div>");
                } else if (error.equals("token_invalido")) {
                    out.print("<div class='error-msg'>Sesión expirada. Vuelve a identificarte.</div>");
                }
            }
        %>

        <form action="Login" method="POST" id="login-form" novalidate>
            <div class="input-group">
                <label for="legajo">N° de Legajo</label>
                <input type="number" id="legajo" name="legajo" placeholder="Ej: 1000" min="1" step="1" required autocomplete="username">
                <div class="validation-msg" id="legajo-error" aria-live="polite"></div>
            </div>

            <div class="input-group">
                <label for="password">Contraseña</label>
                <div class="password-wrapper">
                    <input type="password" id="password" name="password" placeholder="••••••••" required autocomplete="current-password">
                    <button type="button" class="toggle-password" id="toggle-password" aria-label="Mostrar texto" aria-pressed="false">
                        <span id="toggle-password-icon" aria-hidden="true">&#128065;</span>
                    </button>
                </div>
                <div class="validation-msg" id="password-error" aria-live="polite"></div>
            </div>

            <button type="submit" class="btn-submit" id="btn-submit">Entrar al Sistema</button>
        </form>

        <a href="index.jsp" class="back-link">Volver al inicio</a>
    </div>

    <script>
        (function () {
            'use strict';

            var form = document.getElementById('login-form');
            var legajo = document.getElementById('legajo');
            var password = document.getElementById('password');
            var legajoError = document.getElementById('legajo-error');
            var passwordError = document.getElementById('password-error');
            var btn = document.getElementById('btn-submit');

            var toggle = document.getElementById('toggle-password');
            var toggleIcon = document.getElementById('toggle-password-icon');

            toggle.addEventListener('click', function () {
                var mostrando = password.type === 'text';
                password.type = mostrando ? 'password' : 'text';
                toggle.setAttribute('aria-pressed', mostrando ? 'false' : 'true');
                toggle.setAttribute('aria-label', mostrando ? 'Mostrar texto' : 'Ocultar texto');
                toggleIcon.textContent = mostrando ? '\uD83D\uDC41' : '\uD83D\uDE48';
                password.focus();
            });

            function validar() {
                var ok = true;
                legajoError.textContent = '';
                passwordError.textContent = '';

                var valorLegajo = legajo.value.trim();
                if (valorLegajo === '') {
                    legajoError.textContent = 'Ingresa tu número de legajo.';
                    ok = false;
                } else if (!/^\d+$/.test(valorLegajo) || Number(valorLegajo) < 1) {
                    legajoError.textContent = 'El legajo debe ser un número positivo.';
                    ok = false;
                }

                if (password.value.trim() === '') {
                    passwordError.textContent = 'Ingresa tu contraseña.';
                    ok = false;
                }
                return ok;
            }

            form.addEventListener('submit', function (evento) {
                if (!validar()) {
                    evento.preventDefault();
                    return;
                }
                btn.disabled = true;
                btn.innerHTML = '<span class="spinner-login" aria-hidden="true"></span>Ingresando...';
            });

            legajo.addEventListener('input', function () {
                if (legajoError.textContent) { legajoError.textContent = ''; }
            });
            password.addEventListener('input', function () {
                if (passwordError.textContent) { passwordError.textContent = ''; }
            });
        })();
    </script>

</body>
</html>
