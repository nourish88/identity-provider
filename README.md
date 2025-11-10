# Notes

status.podIP - kubernetes pod ip

minikube service ks-console -n kubesphere-system

minikube service juga-keycloak

kubectl patch users admin -p '{"spec":{"password":"PASS"}}' --type='merge' && kubectl annotate users admin iam.kubesphere.io/password-encrypted-

echo -n 'test' | openssl base64


helm install rancher rancher-latest/rancher \
  --namespace cattle-system \
  --set hostname=rancher.my.org \
  --set bootstrapPassword=admin

# If you have installed the CRDs manually, instead of setting `installCRDs` or `crds.enabled` to `true` in your Helm install command, you should upgrade your CRD resources before upgrading the Helm chart:
kubectl apply -f https://github.com/cert-manager/cert-manager/releases/download/v1.16.2/cert-manager.crds.yaml

# Add the Jetstack Helm repository
helm repo add jetstack https://charts.jetstack.io

# Update your local Helm chart repository cache
helm repo update

# Install the cert-manager Helm chart
helm install cert-manager jetstack/cert-manager \
  --namespace cert-manager \
  --create-namespace \
  --set crds.enabled=true