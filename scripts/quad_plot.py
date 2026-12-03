from plot import *

classes = ["A","B","C","D"]
nrow = ncol = 2
axes = []
fig, axs = plt.subplots(nrows=nrow, ncols=ncol, figsize=(10, 8))
for i, row in enumerate(axs):
    for j, ax in enumerate(row):
        axes.append(ax)

ax:plt.Axes
for cls, ax in zip(classes,axes):
    ax.set_title(f"Dataset <{cls}>")
    ax.set_ylabel("Execution time (ms)")
    ax.set_xlabel("Dataset size")
    plot(ax,f"sweep_{cls}.txt","sweep algorithm")
    plot(ax,f"main_algo_{cls}.txt","MBC algorithm")
    ax.legend()

fig.tight_layout()
plt.show()