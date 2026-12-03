import os
import matplotlib.pyplot as plt

# benchmark text files written by the Java code live in ../results
RESULTS_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "results")

"""This is how we made our figures. Simply run the .py files to see.
But all the important code is in JAVA (src).
"""


def plot(ax:plt.Axes,filename:str,label:str):
    
    with open(os.path.join(RESULTS_DIR, filename),"r") as file:
        lines = file.read().split("\n")
        X=[]
        Y=[]
        
        for line in lines:
            if line!="":
                N,C = [float(word) for word in line.split(":")]
                X.append(N)
                Y.append(C)
        
        ax.plot(X,Y,label = label)
    
def plot_files(*filenames,labels=None):
    fig = plt.figure()
    ax = plt.subplot(1,1,1)
    ax.set_xlabel("Size of the dataset")
    ax.set_ylabel("Execution time (ms)")
    for i,filename in enumerate(filenames):
        if labels==None:
            plot(ax,filename,filename.replace(".txt",""))
        else:
            plot(ax,filename,labels[i])
    ax.legend()
    plt.show()
    




if __name__=="__main__":
    
    fig = plt.figure()
    ax = plt.subplot(1,1,1)
    plot(ax,"sweep.txt",label="sweep")
    plot(ax,"sort.txt",label="sort")
    ax.legend()
    plt.show()
    
    
    