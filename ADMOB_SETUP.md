# 🎯 GUÍA RÁPIDA: Configurar AdMob en 10 minutos

## ⚡ Paso 1: Crear cuenta en AdMob (5 min)

1. Ve a: https://admob.google.com
2. Inicia sesión con tu cuenta de Google
3. Acepta los términos y condiciones
4. Completa la información básica

## 📱 Paso 2: Crear tu App en AdMob (2 min)

1. En AdMob, haz clic en "Apps" → "Add App"
2. Selecciona "No" si la app aún no está publicada
3. Plataforma: **Android**
4. Nombre de la app: **2048 Game** (o el que prefieras)
5. Haz clic en "Add"

¡Te darán un **App ID**! Guárdalo, lo necesitas.

Ejemplo: `ca-app-pub-1234567890123456~1234567890`

## 🎬 Paso 3: Crear las 3 unidades de anuncios (3 min)

### 3.1 Banner Ad

1. En tu app, clic en "Ad units" → "Add ad unit"
2. Selecciona **Banner**
3. Nombre: "Banner Principal"
4. Copia el **Ad unit ID** que te dan

### 3.2 Interstitial Ad

1. "Add ad unit" → **Interstitial**
2. Nombre: "Interstitial Game Over"
3. Copia el **Ad unit ID**

### 3.3 Rewarded Video Ad

1. "Add ad unit" → **Rewarded**
2. Nombre: "Rewarded Undo"
3. Copia el **Ad unit ID**

## 🔧 Paso 4: Pegar los IDs en el código

### 4.1 En AndroidManifest.xml (línea 20-22):

```xml
<meta-data
    android:name="com.google.android.gms.ads.APPLICATION_ID"
    android:value="TU_APP_ID_AQUI"/>
```

Reemplaza `TU_APP_ID_AQUI` con el App ID del Paso 2.

### 4.2 En MainActivity.java (líneas 29-31):

```java
private static final String BANNER_AD_UNIT_ID = "TU_BANNER_ID";
private static final String INTERSTITIAL_AD_UNIT_ID = "TU_INTERSTITIAL_ID";
private static final String REWARDED_AD_UNIT_ID = "TU_REWARDED_ID";
```

Reemplaza con los IDs del Paso 3.

## ✅ ¡Listo!

Ahora compila y prueba la app. Los anuncios de prueba deberían funcionar.

## 📋 Checklist antes de publicar:

- [ ] App ID reemplazado en AndroidManifest.xml
- [ ] Los 3 Ad Unit IDs reemplazados en MainActivity.java
- [ ] Probado en dispositivo real
- [ ] Anuncios funcionan correctamente
- [ ] Privacy Policy creada (requerido por AdMob)

## 🚨 IMPORTANTE:

❌ **NO uses IDs de prueba en producción** - Te banearán de AdMob
✅ **Usa tus propios IDs** antes de publicar en Play Store

## 💰 Cómo ver tus ganancias:

1. Ve a AdMob dashboard
2. Sección "Reports"
3. Verás estadísticas después de 24-48 horas de la primera impresión

## 🎯 Tips para maximizar ingresos:

1. **No abuses de los ads** - Molestan al usuario
2. **Respeta el UX** - Un usuario feliz = más sesiones = más ads
3. **Prueba diferentes ubicaciones** de ads
4. **Analiza métricas** en AdMob cada semana

## 📊 Métricas importantes:

- **eCPM**: Cuánto ganas por cada 1000 impresiones
- **Fill rate**: % de veces que AdMob puede mostrar un ad
- **CTR**: % de clics en los ads
- **Impresiones**: Número total de ads mostrados

## 🆘 Problemas comunes:

### "No ads showing"
- Espera 24 horas (AdMob tarda en activarse)
- Verifica que los IDs estén correctos
- Revisa que tienes internet

### "Invalid activity"
- Nunca hagas clic en tus propios ads
- No pidas a amigos/familia que hagan clic
- AdMob detecta fraude y te banea

### "Low earnings"
- Normal al principio
- Necesitas muchos usuarios activos
- Optimiza ubicación de ads

## 🎓 Recursos útiles:

- Documentación AdMob: https://developers.google.com/admob
- Políticas de AdMob: https://support.google.com/admob/answer/6128543
- Generador Privacy Policy: https://app-privacy-policy-generator.firebaseapp.com/

---

**¿Dudas?** Revisa la documentación oficial de Google AdMob.

**¡Buena suerte con tu monetización!** 💰
