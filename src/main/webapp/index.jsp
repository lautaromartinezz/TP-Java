<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Monsters Inc. - Portal de empleados para la operación del Nivel de Sustos.">
    <title>Monsters Inc. - Bienvenidos</title>
    <link href="https://fonts.googleapis.com/css2?family=Creepster&display=swap" rel="stylesheet">
    <style>
        :root {
            --bg: #0d1117;
            --surface: #161b22;
            --border: #30363d;
            --accent: #00ff66;
            --text: #c9d1d9;
            --muted: #8b949e;
        }
        * { box-sizing: border-box; }
        body {
            background-color: var(--bg);
            color: #fff;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            margin: 0;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 32px 20px;
            text-align: center;
        }
        .landing {
            width: 100%;
            max-width: 900px;
        }
        h1 {
            font-family: 'Creepster', system-ui;
            font-size: clamp(3rem, 10vw, 5rem);
            color: var(--accent);
            text-shadow: 0 0 20px rgba(0, 255, 102, 0.4);
            margin: 0 0 10px;
            letter-spacing: 2px;
        }
        .tagline {
            color: var(--muted);
            font-size: clamp(1rem, 2.5vw, 1.2rem);
            max-width: 640px;
            margin: 0 auto 40px;
            line-height: 1.6;
        }
        .benefits {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 16px;
            margin-bottom: 40px;
        }
        .benefit {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 10px;
            padding: 22px 18px;
            text-align: left;
        }
        .benefit-icon {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 40px;
            height: 40px;
            border-radius: 8px;
            background: rgba(0, 255, 102, 0.1);
            color: var(--accent);
            font-size: 1.25rem;
            margin-bottom: 12px;
        }
        .benefit h2 {
            font-size: 1rem;
            margin: 0 0 6px;
            color: #fff;
        }
        .benefit p {
            color: var(--muted);
            font-size: 0.9rem;
            line-height: 1.5;
            margin: 0;
        }
        .btn-login {
            display: inline-block;
            padding: 15px 34px;
            background-color: transparent;
            color: var(--accent);
            border: 2px solid var(--accent);
            border-radius: 8px;
            font-size: 1.1rem;
            text-decoration: none;
            font-weight: bold;
            transition: background-color 0.25s, color 0.25s, box-shadow 0.25s;
        }
        .btn-login:hover,
        .btn-login:focus-visible {
            background-color: var(--accent);
            color: var(--bg);
            box-shadow: 0 0 15px rgba(0, 255, 102, 0.5);
            outline: none;
        }
        .footer-note {
            margin-top: 36px;
            color: #484f58;
            font-size: 0.8rem;
        }
        @media (max-width: 480px) {
            body { padding: 24px 16px; }
            .btn-login { width: 100%; }
        }
    </style>
</head>
<body>
    <main class="landing">
        <h1>Monsters Inc.</h1>
        <p class="tagline">Energía limpia, segura y confiable. Liderando la industria de recolección de gritos infantiles para iluminar Monstruópolis.</p>

        <section class="benefits" aria-label="Beneficios del portal">
            <article class="benefit">
                <span class="benefit-icon" aria-hidden="true">&#9889;</span>
                <h2>Energía limpia</h2>
                <p>Convertimos cada susto en energía renovable para toda la ciudad.</p>
            </article>
            <article class="benefit">
                <span class="benefit-icon" aria-hidden="true">&#128337;</span>
                <h2>Operación 24/7</h2>
                <p>La planta nunca se detiene: turnos coordinados todos los días.</p>
            </article>
            <article class="benefit">
                <span class="benefit-icon" aria-hidden="true">&#128274;</span>
                <h2>Acceso seguro</h2>
                <p>Solo empleados autorizados ingresan al Nivel de Sustos.</p>
            </article>
        </section>

        <a href="login.jsp" class="btn-login">Acceso a Empleados</a>

        <p class="footer-note">Monsters Inc. &middot; Portal interno de empleados</p>
    </main>
</body>
</html>
