package com.kaizenchandra.designpattern.gof.creational;

import java.io.File;

public class AbstractFactory {
    interface CloudFactory {
        ComputeInstance createComputeInstance();
        StorageBucket createStorageBucket();
    }

    interface ComputeInstance {
        void start();
    }
    interface StorageBucket {
        void uploadFile(File file);
    }

    record AWSEC2Instance()implements ComputeInstance {
        @Override
        public void start() {
            IO.println("Start AWS EC2 Instance");
        }
    }
    record AWSS3BucketStorage() implements StorageBucket {
        @Override
        public void uploadFile(File file) {
            IO.println("Upload File to AWS S3 BUCKET "+file.getAbsolutePath());
        }
    }
    record AzureVMInstance()implements ComputeInstance {
        @Override
        public void start() {
            IO.println("Start Azure VM Instance");

        }
    }
    record AzureBlobStorage()implements StorageBucket {
        @Override
        public void uploadFile(File file) {
            IO.println("Upload File to Azure Blob Storage "+file.getAbsolutePath());

        }
    }



    static class AWSCloudFactory implements CloudFactory {


        @Override
        public ComputeInstance createComputeInstance() {
            return new AWSEC2Instance();
        }

        @Override
        public StorageBucket createStorageBucket() {
            return new AWSS3BucketStorage();
        }
    }
    static class AzureCloudFactory implements CloudFactory {


        @Override
        public ComputeInstance createComputeInstance() {
            return new AzureVMInstance();
        }

        @Override
        public StorageBucket createStorageBucket() {
            return new AzureBlobStorage();
        }
    }

    static void main() {
        CloudFactory abstractProductFactory = new AzureCloudFactory();
        abstractProductFactory.createComputeInstance().start();
        abstractProductFactory.createStorageBucket().uploadFile(new File("/test"));
    }
}
