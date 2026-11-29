#!/usr/bin/env groovy

def buildImage(String imageTag) {
    echo "building the application docker image with tag ${imageTag}..."
    withCredentials([usernamePassword(credentialsId: 'dockerhub-cred', passwordVariable: 'DOCKERHUB_PASSWORD', usernameVariable: 'DOCKERHUB_USERNAME')]) {
        sh "docker build -t peteroyelegbin/todo-fastapi:$imageTag ."
        sh 'echo "$DOCKERHUB_PASSWORD" | docker login -u "$DOCKERHUB_USERNAME" --password-stdin'
        sh "docker push peteroyelegbin/todo-fastapi:$imageTag"
        sh "docker rmi peteroyelegbin/todo-fastapi:$imageTag"
    }
}

def deployApp(String imageTag) {
    echo "deploying the application docker image with tag ${imageTag}..."
    def dockerCmd = 'docker run -p 8000:8000 -d peteroyelegbin/todo-fastapi:' + imageTag
    echo "Executing command on remote server: ${dockerCmd}"
    // sshagent(["ec2-server-key"]) {
    //     sh "ssh -o StrictHostKeyChecking=no ec2-user@172.81.23.6 ${dockerCmd}"
    // }
}

return this
