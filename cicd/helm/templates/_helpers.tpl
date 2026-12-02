{{/* 리소스 이름 접두사. 기본은 release 이름(callog) → callog-app, callog-web, callog-redis */}}
{{- define "callog.fullname" -}}
{{- if .Values.fullnameOverride -}}
{{- .Values.fullnameOverride | trunc 50 | trimSuffix "-" -}}
{{- else -}}
{{- .Release.Name | trunc 50 | trimSuffix "-" -}}
{{- end -}}
{{- end -}}

{{- define "callog.name" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{- define "callog.labels" -}}
helm.sh/chart: {{ printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
app.kubernetes.io/name: {{ include "callog.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
app.kubernetes.io/part-of: callog
{{- end -}}

{{/* 사용법: include "callog.selectorLabels" (dict "root" . "component" "app") */}}
{{- define "callog.selectorLabels" -}}
app.kubernetes.io/name: {{ include "callog.name" .root }}
app.kubernetes.io/instance: {{ .root.Release.Name }}
app.kubernetes.io/component: {{ .component }}
{{- end -}}

{{- define "callog.appName" -}}{{ include "callog.fullname" . }}-app{{- end -}}
{{- define "callog.webName" -}}{{ include "callog.fullname" . }}-web{{- end -}}
{{- define "callog.redisName" -}}{{ include "callog.fullname" . }}-redis{{- end -}}
{{- define "callog.appSecretName" -}}{{ include "callog.fullname" . }}-app-env{{- end -}}
